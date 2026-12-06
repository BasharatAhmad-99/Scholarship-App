package service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

/**
 * All input checks are in this one class, so the rules are not repeated in the screens.
 * Every method either returns the clean value or throws a ValidationException.
 */
public final class Validator {
    // STRICT + "uuuu" means impossible dates such as 45-02-2027 or 29-02-2027 are rejected.
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Pattern ROLL_NO = Pattern.compile("^\\d{2}[Pp]-\\d{4}$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,49}$");

    private Validator() { }

    public static String required(String label, String text) throws ValidationException {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(label + " is required.");
        }
        return text.trim();
    }

    public static double number(String label, String text) throws ValidationException {
        String clean = required(label, text);
        try {
            return Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " must be a number.");
        }
    }

    public static double positive(String label, String text) throws ValidationException {
        double value = number(label, text);
        if (value <= 0) {
            throw new ValidationException(label + " must be greater than 0.");
        }
        return value;
    }

    public static double notNegative(String label, String text) throws ValidationException {
        double value = number(label, text);
        if (value < 0) {
            throw new ValidationException(label + " cannot be negative.");
        }
        return value;
    }

    public static double cgpa(String label, String text) throws ValidationException {
        double value = number(label, text);
        if (value < 0.0 || value > 4.0) {
            throw new ValidationException(label + " must be between 0.0 and 4.0.");
        }
        return value;
    }

    public static LocalDate date(String label, String text) throws ValidationException {
        String clean = required(label, text);
        try {
            return LocalDate.parse(clean, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new ValidationException(label + " is not a real date. Use dd-MM-yyyy, for example 15-03-2027.");
        }
    }

    public static String rollNo(String text) throws ValidationException {
        String clean = required("Roll number", text).toUpperCase();
        if (!ROLL_NO.matcher(clean).matches()) {
            throw new ValidationException("Roll number must look like 25P-0522.");
        }
        return clean;
    }

    public static String personName(String text) throws ValidationException {
        String clean = required("Name", text);
        if (!NAME.matcher(clean).matches()) {
            throw new ValidationException("Name can only have letters and spaces.");
        }
        return clean;
    }

    public static int score(String text) throws ValidationException {
        double value = number("Score", text);
        if (value != Math.floor(value) || value < 0 || value > 100) {
            throw new ValidationException("Score must be a whole number from 0 to 100.");
        }
        return (int) value;
    }
}
