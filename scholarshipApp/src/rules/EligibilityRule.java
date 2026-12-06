package rules;

import model.Scholarship;
import model.Student;

/**
 * OCP: every eligibility condition is a class that implements this interface.
 * To add a new condition we write a new class. Nothing else is edited.
 */
public interface EligibilityRule {
    /** @return null if the student passes, or the reason text if the student fails. */
    String check(Student student, Scholarship scholarship);
}
