package service;

import model.Application;
import model.ApplicationStatus;

/** SRP: only this class links an approved award to the fee account (FR-10). */
public class FeeService {
    private final FeeAccountGateway gateway;

    public FeeService(FeeAccountGateway gateway) {
        this.gateway = gateway;
    }

    public boolean linkAward(Application application) {
        double amount = application.getScholarship().getAmount();
        boolean posted = gateway.postAward(application.getStudent().getRollNo(), amount);
        if (posted) {
            application.getScholarship().addAward(amount);
            application.setStatus(ApplicationStatus.FEE_LINKED);
        }
        return posted;
    }
}
