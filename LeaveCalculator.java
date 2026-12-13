import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Set;

public class LeaveCalculator {
    private static final Set<LocalDate> HOLIDAYS = new HashSet<>();

    // One yyyy-MM-dd date per line; lines starting with # are comments
    public static void loadHolidays(String fileName) {
        HOLIDAYS.clear();
        Path file = Path.of(fileName);
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file)) {
                String text = line.trim();
                if (text.isEmpty() || text.startsWith("#")) continue;
                try {
                    HOLIDAYS.add(LocalDate.parse(text));
                } catch (DateTimeParseException e) {
                    System.out.println("Skipping bad holiday date: " + text);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading holidays: " + e.getMessage());
        }
    }

    // Excludes Saturdays, Sundays and listed holidays
    public static int calculateBusinessDays(LocalDate startDate, LocalDate endDate) {
        int businessDays = 0;
        for (LocalDate day = startDate; !day.isAfter(endDate); day = day.plusDays(1)) {
            DayOfWeek weekday = day.getDayOfWeek();
            if (weekday != DayOfWeek.SATURDAY && weekday != DayOfWeek.SUNDAY
                    && !HOLIDAYS.contains(day)) {
                businessDays++;
            }
        }
        return businessDays;
    }

    // Negative result means the leave has already expired
    public static long daysUntilExpiration(LocalDate leaveDate, int expirationDays) {
        return ChronoUnit.DAYS.between(LocalDate.now(), leaveDate.plusDays(expirationDays));
    }
}
