package model;

/** The states an application goes through (same names as the state machine in Assignment 2). */
public enum ApplicationStatus {
    UNDER_REVIEW("Under Review"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    FEE_LINKED("Fee Linked");

    private final String label;

    ApplicationStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
