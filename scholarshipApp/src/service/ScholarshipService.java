package service;

import model.Scholarship;
import repository.ApplicationRepository;
import repository.ScholarshipRepository;

import java.time.LocalDate;
import java.util.List;

/** CRUD for scholarships (FR-01, FR-02). Checks the input before saving. */
public class ScholarshipService {
    private final ScholarshipRepository scholarships;
    private final ApplicationRepository applications;

    public ScholarshipService(ScholarshipRepository scholarships, ApplicationRepository applications) {
        this.scholarships = scholarships;
        this.applications = applications;
    }

    // ---- Create
    public Scholarship create(String title, String amount, String minCgpa,
                              String maxIncome, String deadline, String totalFund)
            throws ValidationException {
        Scholarship s = build(title, amount, minCgpa, maxIncome, deadline, totalFund, true);
        return scholarships.save(s);
    }

    // ---- Read
    public List<Scholarship> getAll() {
        return scholarships.findAll();
    }

    public List<Scholarship> getOpenScholarships() {
        List<Scholarship> open = new java.util.ArrayList<>();
        for (Scholarship s : scholarships.findAll()) {
            if (s.isOpen(LocalDate.now())) {
                open.add(s);
            }
        }
        return open;
    }

    // ---- Update
    public void update(int id, String title, String amount, String minCgpa,
                       String maxIncome, String deadline, String totalFund)
            throws ValidationException {
        Scholarship existing = scholarships.findById(id);
        if (existing == null) {
            throw new ValidationException("Select a scholarship from the table first.");
        }
        Scholarship checked = build(title, amount, minCgpa, maxIncome, deadline, totalFund, false);
        if (checked.getTotalFund() < existing.getAmountAwarded()) {
            throw new ValidationException("Total fund cannot be less than the amount already awarded ("
                    + (long) existing.getAmountAwarded() + ").");
        }
        existing.update(checked.getTitle(), checked.getAmount(), checked.getMinCgpa(),
                checked.getMaxFamilyIncome(), checked.getDeadline(), checked.getTotalFund());
    }

    // ---- Delete
    public void delete(int id) throws ValidationException {
        if (scholarships.findById(id) == null) {
            throw new ValidationException("Select a scholarship from the table first.");
        }
        if (applications.existsForScholarship(id)) {
            throw new ValidationException("This scholarship already has applications, so it cannot be deleted.");
        }
        scholarships.delete(id);
    }

    /** Checks every field and builds a scholarship object. Used by both create and update. */
    private Scholarship build(String title, String amount, String minCgpa, String maxIncome,
                              String deadline, String totalFund, boolean mustBeInFuture)
            throws ValidationException {
        String cleanTitle = Validator.required("Title", title);
        double cleanAmount = Validator.positive("Amount", amount);
        double cleanCgpa = Validator.cgpa("Minimum CGPA", minCgpa);
        double cleanIncome = Validator.notNegative("Maximum family income", maxIncome);
        LocalDate cleanDeadline = Validator.date("Deadline", deadline);
        double cleanFund = Validator.positive("Total fund", totalFund);

        if (mustBeInFuture && cleanDeadline.isBefore(LocalDate.now())) {
            throw new ValidationException("Deadline cannot be in the past.");
        }
        if (cleanAmount > cleanFund) {
            throw new ValidationException("Amount cannot be more than the total fund.");
        }
        return new Scholarship(cleanTitle, cleanAmount, cleanCgpa, cleanIncome, cleanDeadline, cleanFund);
    }
}
