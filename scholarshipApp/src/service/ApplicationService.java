package service;

import model.Application;
import model.Scholarship;
import model.Student;
import repository.ApplicationRepository;
import rules.EligibilityChecker;
import rules.EligibilityResult;

import java.time.LocalDate;
import java.util.List;

/** Student side: apply for a scholarship (FR-04, FR-06) and track status (FR-07). */
public class ApplicationService {
    private final ApplicationRepository applications;
    private final EligibilityChecker eligibilityChecker;   // given from outside (dependency injection)

    public ApplicationService(ApplicationRepository applications, EligibilityChecker eligibilityChecker) {
        this.applications = applications;
        this.eligibilityChecker = eligibilityChecker;
    }

    /**
     * Wrong input, a closed deadline or a duplicate application throws ValidationException.
     * Otherwise the eligibility result is returned. The application is saved only if eligible.
     */
    public EligibilityResult submit(Scholarship scholarship, String rollNo, String name,
                                    String cgpa, String familyIncome) throws ValidationException {
        if (scholarship == null) {
            throw new ValidationException("Please choose a scholarship.");
        }
        String cleanRoll = Validator.rollNo(rollNo);
        String cleanName = Validator.personName(name);
        double cleanCgpa = Validator.cgpa("CGPA", cgpa);
        double cleanIncome = Validator.notNegative("Family income", familyIncome);

        if (!scholarship.isOpen(LocalDate.now())) {
            throw new ValidationException("The deadline for this scholarship has passed.");
        }
        if (applications.existsFor(cleanRoll, scholarship.getId())) {
            throw new ValidationException("You have already applied for this scholarship.");
        }

        Student student = new Student(cleanRoll, cleanName, cleanCgpa, cleanIncome);
        EligibilityResult result = eligibilityChecker.check(student, scholarship);
        if (result.isEligible()) {
            applications.save(new Application(student, scholarship, LocalDate.now()));
        }
        return result;
    }

    public List<Application> trackByRollNo(String rollNo) throws ValidationException {
        return applications.findByRollNo(Validator.rollNo(rollNo));
    }

    public List<Application> getAll() {
        return applications.findAll();
    }
}
