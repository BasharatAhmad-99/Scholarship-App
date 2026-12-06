import repository.ApplicationRepository;
import repository.ScholarshipRepository;
import rules.EligibilityChecker;
import service.*;
import ui.MainFrame;

import javax.swing.*;
import java.time.LocalDate;

/** Starts the program. All objects are created here and passed to the classes that need them. */
public class Main {
    public static void main(String[] args) {
        // Repositories
        ScholarshipRepository scholarshipRepo = new ScholarshipRepository();
        ApplicationRepository applicationRepo = new ApplicationRepository();

        // Services (dependencies are injected through the constructors)
        AuditService auditService = new AuditService();
        FeeAccountGateway feeGateway = new DummyFeeAccountGateway();
        FeeService feeService = new FeeService(feeGateway);
        ScholarshipService scholarshipService = new ScholarshipService(scholarshipRepo, applicationRepo);
        ApplicationService applicationService = new ApplicationService(applicationRepo, new EligibilityChecker());
        ReviewService reviewService = new ReviewService(auditService, feeService);

        addSampleData(scholarshipRepo);

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // the default look, if the system one is not available
            }
            new MainFrame(scholarshipService, applicationService, reviewService, auditService).setVisible(true);
        });
    }

    /** Two scholarships so the demo does not start with an empty table. */
    private static void addSampleData(ScholarshipRepository repo) {
        LocalDate nextYear = LocalDate.now().plusMonths(6);
        repo.save(new model.Scholarship("Merit Scholarship", 50000, 3.5, 150000, nextYear, 500000));
        repo.save(new model.Scholarship("Need-Based Aid", 30000, 2.5, 60000, nextYear, 300000));
    }
}
