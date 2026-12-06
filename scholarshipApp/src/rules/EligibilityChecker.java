package rules;

import model.Scholarship;
import model.Student;

/**
 * SRP: this class has one job, deciding if a student is eligible.
 * It does not know which rules exist, it just goes through the scholarship's list.
 */
public class EligibilityChecker {
    public EligibilityResult check(Student student, Scholarship scholarship) {
        EligibilityResult result = new EligibilityResult();
        for (EligibilityRule rule : scholarship.getRules()) {
            String problem = rule.check(student, scholarship);
            if (problem != null) {
                result.addFailure(problem);
            }
        }
        return result;
    }
}
