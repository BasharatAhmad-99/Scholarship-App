package ui;

import model.AuditEntry;
import service.AuditService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Read-only view of the audit log. There are no edit or delete buttons on purpose. */
public class AuditPanel extends JPanel implements Refreshable {
    private final AuditService auditService;
    private final DefaultTableModel tableModel = UiHelper.model("#", "User", "Action", "Date and time");

    public AuditPanel(AuditService auditService) {
        this.auditService = auditService;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTable table = UiHelper.readOnlyTable(tableModel);
        table.getColumnModel().getColumn(2).setPreferredWidth(500);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        for (AuditEntry e : auditService.getEntries()) {
            tableModel.addRow(new Object[]{e.getEntryId(), e.getUserName(), e.getAction(),
                    e.getDateTime().format(UiHelper.DATE_TIME)});
        }
    }
}
