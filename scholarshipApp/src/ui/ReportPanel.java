package ui;

import model.Scholarship;
import service.ScholarshipService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Donor / administration tab: total fund, amount awarded and amount remaining (FR-11). */
public class ReportPanel extends JPanel implements Refreshable {
    private final ScholarshipService scholarshipService;
    private final DefaultTableModel tableModel = UiHelper.model("Scholarship", "Total fund", "Awarded", "Remaining");

    public ReportPanel(ScholarshipService scholarshipService) {
        this.scholarshipService = scholarshipService;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(UiHelper.readOnlyTable(tableModel)), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        for (Scholarship s : scholarshipService.getAll()) {
            tableModel.addRow(new Object[]{s.getTitle(), UiHelper.money(s.getTotalFund()),
                    UiHelper.money(s.getAmountAwarded()), UiHelper.money(s.getRemainingFund())});
        }
    }
}
