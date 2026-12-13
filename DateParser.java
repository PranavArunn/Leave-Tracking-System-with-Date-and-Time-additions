import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class DateParser {
    // "uuuu" with STRICT rejects impossible dates such as 30 February
    private static final String[] FORMATS = {"uuuu-MM-dd", "MM/dd/uuuu", "dd-MM-uuuu"};

    // Tries each supported format; returns null if none match
    public static LocalDate parse(String text) {
        for (String format : FORMATS) {
            LocalDate date = tryParse(text, format);
            if (date != null) return date;
        }
        System.out.println("Could not parse date: " + text);
        return null;
    }

    // For a specific regional format, e.g. "dd/MM/uuuu"
    public static LocalDate parse(String text, String format) {
        LocalDate date = tryParse(text, format);
        if (date == null) System.out.println("Invalid date: " + text + " (expected " + format + ")");
        return date;
    }

    private static LocalDate tryParse(String text, String format) {
        if (text == null) return null;
        try {
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern(format).withResolverStyle(ResolverStyle.STRICT);
            return LocalDate.parse(text.trim(), formatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
