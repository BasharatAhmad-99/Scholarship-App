package service;

/** Thrown when the user gives wrong or incomplete data. The message is shown to the user. */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
