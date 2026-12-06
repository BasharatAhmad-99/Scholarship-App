package ui;

import model.Application;
import service.ApplicationService;
import service.ReviewService;
import service.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Reviewer tab: open an application, give a score and remarks, then approve or reject. */
public class ReviewPanel extends JPanel implements Refreshable {
    private static final String REVIEWER_NAME = "Reviewer";   // there is no real login in this version

    private final ApplicationService applicationService;
    private final ReviewService reviewService;

    private final DefaultTableModel tableModel = UiHelper.model(
            "App #", "Roll No", "Student", "Scholarship", "CGPA", "Income", "Score", "Status");
    private final JTable table = UiHelper.readOnlyTable(tableModel);
    private final JTextField scoreField = new JTextField(6);
    private final JTextArea remarksArea = new JTextArea(3, 30);

    public ReviewPanel(ApplicationService applicationService, ReviewService reviewService) {
        this.applicationService = applicationService;
        this.reviewService = reviewService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildDecisionForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildDecisionForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Decision for the selected application"));
        remarksArea.setLineWrap(true);

        UiHelper.addRow(form, 0, "Score (0-100):", scoreField);
        UiHelper.addRow(form, 1, "Remarks (required):", new JScrollPane(remarksArea));

        JButton approveButton = new JButton("Approve");
        JButton rejectButton = new JButton("Reject");
        approveButton.addActionListener(e -> onDecide(true));
        rejectButton.addActionListener(e -> onDecide(false));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(approveButton);
        buttons.add(rejectButton);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 2;
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        form.add(buttons, c);
        return form;
    }

    private void onDecide(boolean approve) {
        try {
            reviewService.recordDecision(selectedApplication(), scoreField.getText(),
                    remarksArea.getText(), approve, REVIEWER_NAME);
            UiHelper.showInfo(this, approve
                    ? "Application approved and the award was linked to the fee account."
                    : "Application rejected.");
            scoreField.setText("");
            remarksArea.setText("");
            refresh();
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private Application selectedApplication() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        for (Application a : applicationService.getAll()) {
            if (a.getId() == id) {
                return a;
            }
        }
        return null;
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        List<Application> all = applicationService.getAll();
        for (Application a : all) {
            tableModel.addRow(new Object[]{a.getId(), a.getStudent().getRollNo(), a.getStudent().getName(),
                    a.getScholarship().getTitle(), a.getStudent().getCgpa(),
                    UiHelper.money(a.getStudent().getFamilyIncome()),
                    a.getScore() == null ? "-" : a.getScore(), a.getStatus()});
        }
    }
}
