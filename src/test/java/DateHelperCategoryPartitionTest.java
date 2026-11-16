import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fastaccess.tfl.helper.DateHelper;
import com.fastaccess.tfl.helper.DateHelper.DateFormats;

/**
 * Category-partition (black-box) tests for the DateHelper conversion
 * yyyy-MM-dd -> dd/MM/yyyy (parseDate + getDesiredFormat).
 * Test frames and boundaries are taken from datehelper-category-partition.md;
 * expected results come from datehelper-spec.md.
 *
 * Characteristics:
 *   A = year type      (A1 leap / A2 non-leap / A3 century non-leap / A4 century leap)
 *   B = month type     (B1 31-day / B2 30-day / B3 February / B4 outside 1-12 [Error])
 *   C = day position   (C1 first / C2 middle / C3 last valid / C4 past last [Error] / C5 zero [Error])
 *   D = string format  (D1 yyyy-MM-dd / D2 wrong separator / D3 missing part /
 *                       D4 not numeric / D5 empty -- D2..D5 [Error])
 *
 * Valid input   -> expected: the date written as dd/MM/yyyy.
 * Invalid input -> expected: rejected, i.e. parseDate returns 0 (spec G7).
 *
 * 19 frame tests + 6 boundary off-point tests = 25 tests.
 * Boundary on-points and the off-points of boundaries 1, 3 and 9 are not repeated:
 * they are the same inputs as frames.
 */
public class DateHelperCategoryPartitionTest {

    private final Locale originalLocale = Locale.getDefault();

    // Spec G3: month names and AM/PM are in English
    @BeforeEach
    void fixLocale() {
        Locale.setDefault(Locale.US);
    }

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(originalLocale);
    }

    /** Converts a yyyy-MM-dd date to dd/MM/yyyy using DateHelper. */
    private String convert(String date) {
        long time = DateHelper.parseDate(date, DateFormats.D_YYYYMMDD);
        return DateHelper.getDesiredFormat(DateFormats.S_DDMMYYYY, time);
    }

    /** Parses a yyyy-MM-dd date; 0 means rejected (spec G7). */
    private long parse(String date) {
        return DateHelper.parseDate(date, DateFormats.D_YYYYMMDD);
    }

    // ------------------------------------------------------------------
    // Test frames: valid dates
    // ------------------------------------------------------------------

    // F1: A2, B1, C1, D1 -- first day of a 31-day month (and of the year)
    // (also the on-point of boundary 1)
    @Test
    void f1_31DayMonth_firstDay() {
        assertEquals("01/01/2023", convert("2023-01-01"));
    }

    // F2: A2, B1, C2, D1 -- middle day of a 31-day month
    // (also the on-point of boundary 8)
    @Test
    void f2_31DayMonth_middleDay() {
        assertEquals("15/01/2023", convert("2023-01-15"));
    }

    // F3: A2, B1, C3, D1 -- last day of a 31-day month (and of the year)
    // (also the on-point of boundaries 2 and 9)
    @Test
    void f3_31DayMonth_lastDay() {
        assertEquals("31/12/2023", convert("2023-12-31"));
    }

    // F4: A2, B2, C1, D1 -- first day of a 30-day month
    @Test
    void f4_30DayMonth_firstDay() {
        assertEquals("01/04/2023", convert("2023-04-01"));
    }

    // F5: A2, B2, C2, D1 -- middle day of a 30-day month
    @Test
    void f5_30DayMonth_middleDay() {
        assertEquals("15/04/2023", convert("2023-04-15"));
    }

    // F6: A2, B2, C3, D1 -- last day of a 30-day month
    // (also the on-point of boundary 3)
    @Test
    void f6_30DayMonth_lastDay() {
        assertEquals("30/04/2023", convert("2023-04-30"));
    }

    // F7: A2, B3, C1, D1 -- first day of February
    @Test
    void f7_february_firstDay() {
        assertEquals("01/02/2023", convert("2023-02-01"));
    }

    // F8: A2, B3, C2, D1 -- middle day of February
    @Test
    void f8_february_middleDay() {
        assertEquals("15/02/2023", convert("2023-02-15"));
    }

    // F9: A1, B3, C3, D1 -- leap year, so February's last day is the 29th
    // (also the on-point of boundary 4)
    @Test
    void f9_february_lastDay_leapYear() {
        assertEquals("29/02/2024", convert("2024-02-29"));
    }

    // F10: A2, B3, C3, D1 -- non-leap year, so February's last day is the 28th
    // (also the on-point of boundary 5)
    @Test
    void f10_february_lastDay_nonLeapYear() {
        assertEquals("28/02/2023", convert("2023-02-28"));
    }

    // F11: A3, B3, C3, D1 -- 1900 is a century not divisible by 400, so not a leap year:
    // February's last day is the 28th
    // (also the on-point of boundary 6)
    @Test
    void f11_february_lastDay_centuryNonLeapYear() {
        assertEquals("28/02/1900", convert("1900-02-28"));
    }

    // F12: A4, B3, C3, D1 -- 2000 is a century divisible by 400, so a leap year:
    // February's last day is the 29th
    // (also the on-point of boundary 7)
    @Test
    void f12_february_lastDay_centuryLeapYear() {
        assertEquals("29/02/2000", convert("2000-02-29"));
    }

    // ------------------------------------------------------------------
    // Test frames: [Error] blocks -- expected: rejected (parseDate returns 0)
    // ------------------------------------------------------------------

    // F13: B4 [Error] -- month 13 does not exist
    // (also the off-point of boundary 9)
    @Test
    void f13_monthOutOfRange_rejected() {
        assertEquals(0L, parse("2023-13-01"));
    }

    // F14: C4 [Error] -- April has 30 days, so the 31st is past the last day
    // (also the off-point of boundary 3)
    @Test
    void f14_dayPastLastDay_rejected() {
        assertEquals(0L, parse("2023-04-31"));
    }

    // F15: C5 [Error] -- day 00 does not exist
    // (also the off-point of boundary 1)
    @Test
    void f15_dayZero_rejected() {
        assertEquals(0L, parse("2023-01-00"));
    }

    // F16: D2 [Error] -- "/" instead of "-", so not in yyyy-MM-dd
    @Test
    void f16_wrongSeparator_rejected() {
        assertEquals(0L, parse("2023/01/15"));
    }

    // F17: D3 [Error] -- the day is missing
    @Test
    void f17_missingPart_rejected() {
        assertEquals(0L, parse("2023-01"));
    }

    // F18: D4 [Error] -- not a date at all
    @Test
    void f18_notNumeric_rejected() {
        assertEquals(0L, parse("hello"));
    }

    // F19: D5 [Error] -- empty input
    @Test
    void f19_empty_rejected() {
        assertEquals(0L, parse(""));
    }

    // ------------------------------------------------------------------
    // Boundary off-points (new inputs only) -- expected: rejected (parseDate returns 0)
    // ------------------------------------------------------------------

    // Boundary 2: day <= 31 in a 31-day month, off-point one day past the end
    @Test
    void boundary2_31DayMonth_day32_rejected() {
        assertEquals(0L, parse("2023-12-32"));
    }

    // Boundary 4: day <= 29 in February of a leap year, off-point the 30th
    @Test
    void boundary4_leapFebruary_day30_rejected() {
        assertEquals(0L, parse("2024-02-30"));
    }

    // Boundary 5: day <= 28 in February of a non-leap year, off-point the 29th
    @Test
    void boundary5_nonLeapFebruary_day29_rejected() {
        assertEquals(0L, parse("2023-02-29"));
    }

    // Boundary 6: day <= 28 in February of a century non-leap year (1900), off-point the 29th
    @Test
    void boundary6_centuryNonLeapFebruary_day29_rejected() {
        assertEquals(0L, parse("1900-02-29"));
    }

    // Boundary 7: day <= 29 in February of a century leap year (2000), off-point the 30th
    @Test
    void boundary7_centuryLeapFebruary_day30_rejected() {
        assertEquals(0L, parse("2000-02-30"));
    }

    // Boundary 8: month >= 1, off-point month 00
    @Test
    void boundary8_monthZero_rejected() {
        assertEquals(0L, parse("2023-00-15"));
    }
}
