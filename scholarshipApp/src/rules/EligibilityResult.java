package rules;

import java.util.ArrayList;
import java.util.List;

/** Result of checking a student: eligible or not, with the reasons that failed (FR-06). */
public class EligibilityResult {
    private final List<String> failedReasons = new ArrayList<>();

    public void addFailure(String reason) {
        failedReasons.add(reason);
    }

    public boolean isEligible() {
        return failedReasons.isEmpty();
    }

    public List<String> getFailedReasons() {
        return failedReasons;
    }
}
