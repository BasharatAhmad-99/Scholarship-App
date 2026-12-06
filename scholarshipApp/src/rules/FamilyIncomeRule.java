package rules;

import model.Scholarship;
import model.Student;

/** Family income must not be more than the maximum set by the officer. */
public class FamilyIncomeRule implements EligibilityRule {
    @Override
    public String check(Student student, Scholarship scholarship) {
        if (student.getFamilyIncome() > scholarship.getMaxFamilyIncome()) {
            return String.format("Family income %.0f is above the allowed %.0f",
                    student.getFamilyIncome(), scholarship.getMaxFamilyIncome());
        }
        return null;
    }
}
