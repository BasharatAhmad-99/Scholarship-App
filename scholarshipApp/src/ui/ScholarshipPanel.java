package ui;

import model.Scholarship;
import service.ScholarshipService;
import service.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Officer tab: Create, Read, Update and Delete scholarships. */
public class ScholarshipPanel extends JPanel implements Refreshable {
    private final ScholarshipService service;

    private final JTextField titleField = new JTextField(20);
    private final JTextField amountField = new JTextField();
    private final JTextField cgpaField = new JTextField();
    private final JTextField incomeField = new JTextField();
    private final JTextField deadlineField = new JTextField();
    private final JTextField fundField = new JTextField();

    private final DefaultTableModel tableModel = UiHelper.model(
            "ID", "Title", "Amount", "Min CGPA", "Max Family Income", "Deadline", "Total Fund", "Remaining");
    private final JTable table = UiHelper.readOnlyTable(tableModel);

    private int selectedId = 0;   // 0 means nothing is selected

    public ScholarshipPanel(ScholarshipService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formHolder = new JPanel(new BorderLayout());
        formHolder.add(buildForm(), BorderLayout.NORTH);   // keeps the form at the top
        add(formHolder, BorderLayout.WEST);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);   // Title
        table.getColumnModel().getColumn(4).setPreferredWidth(130);   // Max family income
        table.getColumnModel().getColumn(5).setPreferredWidth(100);   // Deadline
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Clicking a row copies it into the form so it can be updated or deleted.
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRow();
            }
        });
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Scholarship details"));
        deadlineField.setToolTipText("Format: dd-MM-yyyy");

        UiHelper.addRow(form, 0, "Title:", titleField);
        UiHelper.addRow(form, 1, "Amount (PKR):", amountField);
        UiHelper.addRow(form, 2, "Minimum CGPA (0-4):", cgpaField);
        UiHelper.addRow(form, 3, "Max family income:", incomeField);
        UiHelper.addRow(form, 4, "Deadline (dd-MM-yyyy):", deadlineField);
        UiHelper.addRow(form, 5, "Total fund (PKR):", fundField);

        JButton addButton = new JButton("Add (Create)");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear form");
        addButton.addActionListener(e -> onAdd());
        updateButton.addActionListener(e -> onUpdate());
        deleteButton.addActionListener(e -> onDelete());
        clearButton.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 6;
        c.gridx = 0;
        c.gridwidth = 2;
        c.insets = new Insets(12, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(buttons, c);
        return form;
    }

    private void onAdd() {
        try {
            service.create(titleField.getText(), amountField.getText(), cgpaField.getText(),
                    incomeField.getText(), deadlineField.getText(), fundField.getText());
            UiHelper.showInfo(this, "Scholarship added.");
            clearForm();
            refresh();
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void onUpdate() {
        try {
            service.update(selectedId, titleField.getText(), amountField.getText(), cgpaField.getText(),
                    incomeField.getText(), deadlineField.getText(), fundField.getText());
            UiHelper.showInfo(this, "Scholarship updated.");
            refresh();
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void onDelete() {
        if (selectedId != 0) {
            int answer = JOptionPane.showConfirmDialog(this, "Delete the selected scholarship?",
                    "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            service.delete(selectedId);
            clearForm();
            refresh();
        } catch (ValidationException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    private void loadSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedId = (Integer) tableModel.getValueAt(row, 0);
        for (Scholarship s : service.getAll()) {
            if (s.getId() == selectedId) {
                titleField.setText(s.getTitle());
                amountField.setText(String.valueOf((long) s.getAmount()));
                cgpaField.setText(String.valueOf(s.getMinCgpa()));
                incomeField.setText(String.valueOf((long) s.getMaxFamilyIncome()));
                deadlineField.setText(s.getDeadline().format(UiHelper.DATE));
                fundField.setText(String.valueOf((long) s.getTotalFund()));
            }
        }
    }

    private void clearForm() {
        selectedId = 0;
        titleField.setText("");
        amountField.setText("");
        cgpaField.setText("");
        incomeField.setText("");
        deadlineField.setText("");
        fundField.setText("");
        table.clearSelection();
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        List<Scholarship> all = service.getAll();
        for (Scholarship s : all) {
            tableModel.addRow(new Object[]{s.getId(), s.getTitle(), UiHelper.money(s.getAmount()),
                    s.getMinCgpa(), UiHelper.money(s.getMaxFamilyIncome()),
                    s.getDeadline().format(UiHelper.DATE), UiHelper.money(s.getTotalFund()),
                    UiHelper.money(s.getRemainingFund())});
        }
    }
}
