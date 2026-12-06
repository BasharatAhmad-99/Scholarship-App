package service;

import model.Application;
import model.ApplicationStatus;
import model.Decision;

import java.time.LocalDate;

/**
 * Reviewer side (FR-08, FR-09). It saves the decision and then calls the other
 * services in order. It does not write the log or post the fee itself (SRP).
 */
public class ReviewService {
    private final AuditService auditService;
    private final FeeService feeService;

    public ReviewService(AuditService auditService, FeeService feeService) {
        this.auditService = auditService;
        this.feeService = feeService;
    }

    public void recordDecision(Application application, String score, String remarks,
                               boolean approve, String reviewerName) throws ValidationException {
        if (application == null) {
            throw new ValidationException("Select an application from the table first.");
        }
        if (application.getStatus() != ApplicationStatus.UNDER_REVIEW) {
            throw new ValidationException("This application already has a decision.");
        }
        int cleanScore = Validator.score(score);
        String cleanRemarks = Validator.required("Remarks", remarks);   // compulsory (FR-09)

        if (approve && application.getScholarship().getRemainingFund() < application.getScholarship().getAmount()) {
            throw new ValidationException("Not enough fund left in this scholarship to approve.");
        }

        application.setScore(cleanScore);
        application.setDecision(new Decision(approve, cleanRemarks, LocalDate.now()));
        application.setStatus(approve ? ApplicationStatus.APPROVED : ApplicationStatus.REJECTED);

        auditService.append(reviewerName, (approve ? "APPROVED" : "REJECTED")
                + " application #" + application.getId()
                + " of " + application.getStudent().getRollNo()
                + " | score " + cleanScore + " | remarks: " + cleanRemarks);

        if (approve) {
            if (feeService.linkAward(application)) {
                auditService.append("System", "Award posted to fee account of "
                        + application.getStudent().getRollNo());
            }
        }
    }
}
