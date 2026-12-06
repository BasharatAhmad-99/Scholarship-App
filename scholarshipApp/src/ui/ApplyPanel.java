package ui;

import model.Application;
import rules.EligibilityResult;
import service.ApplicationService;
import service.ScholarshipService;
import service.ValidationException;
import model.Scholarship;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Student tab: apply for a scholarship and track the status of applications. */
public class ApplyPanel extends JPanel implements Refreshable {
    private final ApplicationService applicationService;
    private final ScholarshipService scholarshipService;

    private final JComboBox<Scholarship> scholarshipBox = new JComboBox<>();
    private final JTextField rollField = new JTextField(15);
    private final JTextField nameField = new JTextField();
    private final JTextField cgpaField = new JTextField();
    private final JTextField incomeField = new JTextField();
    private final JTextArea resultArea = new JTextArea(4, 30);

    private final JTextField trackRollField = new JTextField(12);
    private final DefaultTableModel trackModel = UiHelper.model("App #", "Scholarship", "Submitted on", "Status", "Remarks");
    private final JTable trackTable = UiHelper.readOnlyTable(trackModel);

    public ApplyPanel(ApplicationService applicationService, ScholarshipService scholarshipService) {
        this.applicationService = applicationService;
        this.scholarshipService = scholarshipService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildApplyForm(), BorderLayout.NORTH);
        add(buildTrackSection(), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildApplyForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Apply for a scholarship"));

        UiHelper.addRow(form, 0, "Open scholarship:", scholarshipBox);
        UiHelper.addRow(form, 1, "Roll number (25P-0522):", rollField);
        UiHelper.addRow(form, 2, "Full name:", nameField);
        UiHelper.addRow(form, 3, "CGPA (0-4):", cgpaField);
        UiHelper.addRow(form, 4, "Family income (PKR):", incomeField);

        JButton submitButton = new JButton("Submit application");
        submitButton.addActionListener(e -> onSubmit());
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBorder(BorderFactory.createTitledBorder("Result"));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(8, 6, 4, 6);
        c.gridy = 5;
        form.add(submitButton, c);
        c.gridy = 6;
        form.add(resultArea, c);
        return form;
    }

    private JPanel buildTrackSection() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Track my applications"));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Roll number:"));
        top.add(trackRollField);
        JButton trackButton = new JButton("Show status");
        trackButton.addActionListener(e -> onTrack());
        top.add(trackButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(trackTable), BorderLayout.CENTER);
        return panel;
    }

    private void onSubmit() {
        try {
            EligibilityResult result = applicationService.submit(
                    (Scholarship) scholarshipBox.getSelectedItem(), rollField.getText(),
                    nameField.getText(), cgpaField.getText(), incomeField.getText());

            if (result.isEligible()) {
                resultArea.setText("Application submitted. Status: Under Review.");
                trackRollField.setText(rollField.getText().trim().toUpperCase());
                onTrack();
            } else {
                StringBuilder text = new StringBuilder("Not eligible:\n");
                for (String reason : result.getFailedReasons()) {
                    text.append(" - ").append(reason).append("\n");
                }
                resultArea.setText(text.toString());
            }
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void onTrack() {
        try {
            List<Application> found = applicationService.trackByRollNo(trackRollField.getText());
            trackModel.setRowCount(0);
            for (Application a : found) {
                String remarks = a.getDecision() == null ? "-" : a.getDecision().getRemarks();
                trackModel.addRow(new Object[]{a.getId(), a.getScholarship().getTitle(),
                        a.getSubmittedOn().format(UiHelper.DATE), a.getStatus(), remarks});
            }
            if (found.isEmpty()) {
                UiHelper.showInfo(this, "No applications found for this roll number.");
            }
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        scholarshipBox.removeAllItems();
        for (Scholarship s : scholarshipService.getOpenScholarships()) {
            scholarshipBox.addItem(s);
        }
    }
}
