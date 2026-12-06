package ui;

import service.ApplicationService;
import service.AuditService;
import service.ReviewService;
import service.ScholarshipService;

import javax.swing.*;

/** The main window. One tab for each type of user. */
public class MainFrame extends JFrame {
    public MainFrame(ScholarshipService scholarshipService, ApplicationService applicationService,
                     ReviewService reviewService, AuditService auditService) {
        super("Scholarship and Financial Aid Management System");

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Officer: Scholarships", new ScholarshipPanel(scholarshipService));
        tabs.addTab("Student: Apply", new ApplyPanel(applicationService, scholarshipService));
        tabs.addTab("Reviewer: Applications", new ReviewPanel(applicationService, reviewService));
        tabs.addTab("Audit Log", new AuditPanel(auditService));
        tabs.addTab("Fund Report", new ReportPanel(scholarshipService));

        // Reload the data of a tab whenever the user opens it.
        tabs.addChangeListener(e -> ((Refreshable) tabs.getSelectedComponent()).refresh());

        add(tabs);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}
