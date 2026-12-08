package taskmanager.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Parses dates typed by the user. Accepts ISO {@code yyyy-MM-dd} and dotted {@code d.M.yyyy}.
 *
 * Both formats are resolved STRICTly, so impossible dates such as {@code 31.02.2026}
 * are rejected instead of being silently adjusted to the last valid day of the month.
 * (STRICT mode requires the proleptic year field {@code uuuu} instead of {@code yyyy}.)
 */
public final class DateInput {
    private static final DateTimeFormatter DOTTED =
            DateTimeFormatter.ofPattern("d.M.uuuu").withResolverStyle(ResolverStyle.STRICT);
    /** The built-in ISO formatter already uses STRICT resolution. */
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private DateInput() {
    }

    /**
     * Parses {@code text} (surrounding whitespace is ignored).
     *
     * @throws DateTimeParseException if the text is not a valid date in either format
     */
    public static LocalDate parse(String text) {
        String s = text.trim();
        return LocalDate.parse(s, s.contains(".") ? DOTTED : ISO);
    }
}
