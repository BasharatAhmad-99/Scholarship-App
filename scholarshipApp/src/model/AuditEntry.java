package model;

import java.time.LocalDateTime;

/** One line of the audit log. All fields are final and there are no setters, so it cannot be edited. */
public final class AuditEntry {
    private final int entryId;
    private final String userName;
    private final String action;
    private final LocalDateTime dateTime;

    public AuditEntry(int entryId, String userName, String action, LocalDateTime dateTime) {
        this.entryId = entryId;
        this.userName = userName;
        this.action = action;
        this.dateTime = dateTime;
    }

    public int getEntryId()            { return entryId; }
    public String getUserName()        { return userName; }
    public String getAction()          { return action; }
    public LocalDateTime getDateTime() { return dateTime; }
}
