package local.daybook.planner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class Plan {
    final LocalDate start, end;
    final String key, title;
    Plan(LocalDate date, int mode) {
        start = mode == 0 ? date : mode == 1 ?
            date.minusDays(date.getDayOfWeek().getValue()-1) : date.withDayOfMonth(1);
        end = mode == 0 ? start : mode == 1 ?
            start.plusDays(6) : start.withDayOfMonth(start.lengthOfMonth());
        key = new String[]{"", "week/", "month/"}[mode] + start;
        title = mode == 0 ? format(start, "EEE, d MMM yyyy") :
            format(start, start.getYear()==end.getYear() ? "d MMM" : "d MMM yyyy")
            + " – " + format(end, "d MMM yyyy");
    }
    private String format(LocalDate day, String pattern) {
        return day.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH));
    }
}
