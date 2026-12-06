package rules;

import model.Scholarship;
import model.Student;

/** Student CGPA must be at least the minimum set by the officer. */
public class CgpaRule implements EligibilityRule {
    @Override
    public String check(Student student, Scholarship scholarship) {
        if (student.getCgpa() < scholarship.getMinCgpa()) {
            return String.format("CGPA %.2f is below the required %.2f",
                    student.getCgpa(), scholarship.getMinCgpa());
        }
        return null;
    }
}
