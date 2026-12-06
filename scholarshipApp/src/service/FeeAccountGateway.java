package service;

/**
 * DIP: FeeService depends on this interface, not on the real accounts office system.
 * Today we use DummyFeeAccountGateway. Later a real one can replace it without changing FeeService.
 */
public interface FeeAccountGateway {
    boolean postAward(String rollNo, double amount);
}
