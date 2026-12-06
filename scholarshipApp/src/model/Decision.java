package model;

import java.time.LocalDate;

/** The reviewer's result for one application. Remarks are compulsory (FR-09). */
public class Decision {
    private final boolean approved;
    private final String remarks;
    private final LocalDate decidedOn;

    public Decision(boolean approved, String remarks, LocalDate decidedOn) {
        this.approved = approved;
        this.remarks = remarks;
        this.decidedOn = decidedOn;
    }

    public boolean isApproved()      { return approved; }
    public String getRemarks()       { return remarks; }
    public LocalDate getDecidedOn()  { return decidedOn; }
}
