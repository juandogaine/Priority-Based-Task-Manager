package taskmanager;

import static taskmanager.TestRunner.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import taskmanager.ui.DateInput;

final class DateInputTest {

    static void run() {
        suite("DateInput (strict date parsing)");

        test("impossible dates are rejected in both formats", () -> {
            assertThrows(DateTimeParseException.class, () -> DateInput.parse("31.02.2026"));
            assertThrows(DateTimeParseException.class, () -> DateInput.parse("29.02.2027"));
            assertThrows(DateTimeParseException.class, () -> DateInput.parse("2026-02-31"));
        });

        test("valid dates are accepted in both formats", () -> {
            assertEquals(LocalDate.of(2028, 2, 29), DateInput.parse("29.02.2028"));   // leap year
            assertEquals(LocalDate.of(2027, 1, 5), DateInput.parse("5.1.2027"));      // single digits
            assertEquals(LocalDate.of(2026, 12, 31), DateInput.parse("2026-12-31"));
        });

        test("surrounding whitespace is ignored, garbage is rejected", () -> {
            assertEquals(LocalDate.of(2026, 12, 31), DateInput.parse("  31.12.2026 "));
            assertThrows(DateTimeParseException.class, () -> DateInput.parse("tomorrow"));
            assertThrows(DateTimeParseException.class, () -> DateInput.parse("31.13.2026"));
        });
    }
}
