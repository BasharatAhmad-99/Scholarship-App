package service;

import model.AuditEntry;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Information hiding: the list is private. Other classes can only append() and read.
 * There is no method to edit or delete an entry (FR-12, NFR-03).
 */
public class AuditService {
    private final List<AuditEntry> entries = new ArrayList<>();

    public void append(String userName, String action) {
        entries.add(new AuditEntry(entries.size() + 1, userName, action, LocalDateTime.now()));
    }

    public List<AuditEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
