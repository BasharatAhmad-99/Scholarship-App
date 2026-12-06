package service;

import java.util.HashMap;
import java.util.Map;

/** A pretend fee account system used while developing. It just remembers the amounts. */
public class DummyFeeAccountGateway implements FeeAccountGateway {
    private final Map<String, Double> credits = new HashMap<>();

    @Override
    public boolean postAward(String rollNo, double amount) {
        credits.merge(rollNo, amount, Double::sum);
        return true;
    }
}
