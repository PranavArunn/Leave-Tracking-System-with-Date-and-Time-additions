import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class LeaveRequestFormatter {
    private static final DateTimeFormatter DISPLAY =
            DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter REPORT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z", Locale.ENGLISH);

    public static String formatForDisplay(LocalDate date) {
        return date.format(DISPLAY);
    }

    public static String formatForStorage(LocalDate date) {
        return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public static String formatForReport(LocalDate date) {
        return date.format(REPORT);
    }

    public static String formatTimestamp(ZonedDateTime time, ZoneId zone) {
        return time.withZoneSameInstant(zone).format(TIMESTAMP);
    }
}
