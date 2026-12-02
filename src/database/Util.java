package database;

import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class Util {

    private static final Pattern NIC = Pattern.compile("^([0-9]{9}[vVxX]|[0-9]{12})$");
    private static final Pattern PHONE = Pattern.compile("^(0[0-9]{9}|\\+94[0-9]{9})$");
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    private Util() { }

    public static boolean validNic(String s) { return NIC.matcher(s).matches(); }

    public static boolean validPhone(String s) { return PHONE.matcher(s).matches(); }

    public static LocalDate parseDate(String s) {
        try { return LocalDate.parse(s.trim()); } catch (DateTimeParseException e) { return null; }
    }

    public static String money(double v) { return "Rs. " + MONEY.format(v); }

    /** Turns raw JDBC errors into messages a gym receptionist can understand. */
    public static String friendly(SQLException e) {
        String m = String.valueOf(e.getMessage()).toLowerCase();
        if (e.getErrorCode() == 1062 || m.contains("duplicate")) return "This value already exists (duplicate NIC / username).";
        if (e.getErrorCode() == 1451 || m.contains("cannot delete or update a parent row"))
            return "This record is used elsewhere (sessions, payments, equipment...) so it can't be deleted.";
        if (e.getErrorCode() == 1452) return "The selected related record no longer exists.";
        if (m.contains("communications link") || m.contains("connection refused") || m.contains("unknown database") || e.getErrorCode() == 1045)
            return "Cannot connect to the database. Check MySQL is running, greenleaf.sql is imported and\nthe username/password in classes/MySQL.java (or db.properties) are right.";
        return "Database error: " + e.getMessage();
    }
}
