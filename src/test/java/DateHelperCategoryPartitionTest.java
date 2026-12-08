import com.fastaccess.tfl.helper.DateHelper;
import com.fastaccess.tfl.helper.DateHelper.DateFormats;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Category-Partition Test Suite for DateHelper.
 *
 * PART A - Date format conversion (the case study: "Convert dates between different
 * formats (YYYY-MM-DD to DD/MM/YYYY)"). A conversion is parseDate(date, from) followed by
 * getDesiredFormat(to, result):  convert(date, from, to) -> String
 *
 * A1. Parameters & Environment:
 *    - Parameters: date (String), from (DateFormats), to (DateFormats)
 *    - Environment: Locale.getDefault() (month names such as "Mar" depend on the locale)
 *
 * A2. Characteristics & Blocks:
 *    - Source format (from):
 *        S1: D_YYYYMMDD   "yyyy-MM-dd"
 *        S2: S_DDMMYYYY   "dd/MM/yyyy"
 *        S3: D_DDMMYYYY_N "dd-MMM-yyyy" (month name)      [property monthName]
 *    - Target format (to):
 *        T1: S_DDMMYYYY   "dd/MM/yyyy"
 *        T2: D_YYYYMMDD   "yyyy-MM-dd"
 *        T3: D_DDMMYYYY_N "dd-MMM-yyyy" (month name)      [property monthName]
 *    - Date value:
 *        V1: ordinary date (15 March 2024)
 *        V2: leap day (29 February 2024)                   [boundary]
 *        V3: last day of the year (31 December 2025)       [boundary]
 *        V4: impossible date (29 February 2023)            [error]
 *        V5: malformed text ("bad-date")                    [error]
 *        V6: real date written in another pattern than from [error]
 *    - Locale (Environment):
 *        L1: Locale.US
 *        L2: Locale.CANADA                                  [if monthName]
 *    - Oracle for [error] blocks: no spec says how invalid input is rejected, but an
 *      invalid input must NOT come out as a date ("Incorrect conversions can result in
 *      data inconsistency"), so the test checks that the result is not a dd/MM/yyyy date.
 *
 * A3. Test Frames (each block at least once; [error] blocks once each):
 *    - CF1: (S1, T1, V1, L1) -> ("2024-03-15")  => "15/03/2024"  (case-study example)
 *    - CF2: (S2, T2, V1, L1) -> ("15/03/2024")  => "2024-03-15"
 *    - CF3: (S1, T3, V1, L1) -> ("2024-03-15")  => "15-Mar-2024"
 *    - CF4: (S3, T2, V2, L1) -> ("29-Feb-2024") => "2024-02-29"
 *    - CF5: (S2, T3, V3, L1) -> ("31/12/2025")  => "31-Dec-2025"
 *    - CF6: (S3, T1, V1, L2) -> ("15-Mar-2024") => "15/03/2024"
 *    - CF7: (V4) [error] -> ("2023-02-29", S1 -> T1) => not a date
 *    - CF8: (V5) [error] -> ("bad-date",   S1 -> T1) => not a date
 *    - CF9: (V6) [error] -> ("15/03/2024", S1 -> T1) => not a date
 *
 * PART B - The 3 "between two dates" methods:
 *   getDaysBetweenTwoDate / getHoursBetweenTwoDate / getMinutesBetweenTwoDates
 *   (String old, String newDate, DateFormats dateFormats)
 *
 * B1. Parameters & Environment:
 *    - Parameters: old (String), newDate (String), dateFormats (DateFormats)
 *    - Environment: Locale.getDefault() (JVM default locale affecting AM/PM symbol parsing)
 *
 * B2. Characteristics, Blocks & Constraints:
 *    - Method (unit of the result):
 *        M1: getDaysBetweenTwoDate      (days)
 *        M2: getHoursBetweenTwoDate     (hours)
 *        M3: getMinutesBetweenTwoDates  (minutes)
 *    - old (Start Date):
 *        O1: Malformed / unparseable string       [error]               -> returns null
 *        O2: Valid date earlier than newDate      [property validDates]
 *        O3: Valid date equal to newDate          [single]              -> returns 0L
 *        O4: Valid date later than newDate        [property validDates]
 *    - newDate (End Date):
 *        N1: Malformed / unparseable string       [error]               -> returns null
 *        N2: Valid date matching dateFormats      [if validDates]
 *        N3: Valid date in wrong format pattern   [error]               -> returns null
 *    - dateFormats (Enum):
 *        F1: Slash date (S_DDMMYYYY: "dd/MM/yyyy")                    [property noAmPm]
 *        F2: Month-name date (D_DDMMYYYY_N: "dd-MMM-yyyy")            [property noAmPm]
 *        F3: 12-hour datetime (D_YYYYMMDDHHMMA: "yyyy-MM-dd, hh:mma") [property hasAmPm]
 *    - Locale (Environment):
 *        L1: Locale.US (en_US - parses "AM"/"PM")
 *        L2: Locale.CANADA (en_CA - expects "a.m."/"p.m.")    [if hasAmPm]
 *
 * B3. Test Frames (M1 covers every block; M2 and M3 get one [error] frame and one
 *     frame that only that unit can show: a difference smaller than a day / an hour):
 *    M1 (days):
 *    - TF1:  (O1) [error]          -> ("bad-date", "15/05/2026", S_DDMMYYYY)       => null
 *    - TF2:  (N1) [error]          -> ("10/05/2026", "bad-date", S_DDMMYYYY)       => null
 *    - TF3:  (N3) [error]          -> ("10/05/2026", "2026-05-15", S_DDMMYYYY)     => null
 *    - TF4:  (O3, N2, F1) [single] -> ("15/05/2026", "15/05/2026", S_DDMMYYYY)     => 0L
 *    - TF5:  (O2, N2, F1, L1)      -> ("10/05/2026", "15/05/2026", S_DDMMYYYY)     => -5L
 *    - TF6:  (O4, N2, F2, L1)      -> ("20-May-2026", "13-May-2026", D_DDMMYYYY_N) => 7L
 *    - TF7:  (O2, N2, F2, L1)      -> ("28-Feb-2024", "01-Mar-2024", D_DDMMYYYY_N) => -2L
 *    - TF8:  (O2, N2, F3, L1)      -> ("2026-05-10, 08:00AM", "2026-05-18, 08:00AM", D_YYYYMMDDHHMMA) => -8L
 *    - TF9:  (O4, N2, F3, L2)      -> ("2026-05-20, 10:00AM", "2026-05-15, 10:00AM", D_YYYYMMDDHHMMA) => 5L
 *    M2 (hours):
 *    - TF10: (O1) [error]          -> ("bad-date", "15/05/2026", S_DDMMYYYY)       => null
 *    - TF14: (O2, N2, F3, L1)      -> ("2026-05-10, 11:00AM", "2026-05-10, 01:00PM", D_YYYYMMDDHHMMA) => -2L
 *    M3 (minutes):
 *    - TF16: (N1) [error]          -> ("10/05/2026", "bad-date", S_DDMMYYYY)       => null
 *    - TF20: (O2, N2, F3, L1)      -> ("2026-05-10, 08:00AM", "2026-05-10, 08:45AM", D_YYYYMMDDHHMMA) => -45L
 *    (TF11-TF13, TF15, TF17-TF19, TF21 were removed: they repeated a days frame x24 / x1440)
 */

public class DateHelperCategoryPartitionTest {

    private Locale defaultLocale;

    @BeforeEach
    void saveLocale() {
        defaultLocale = Locale.getDefault();
        Locale.setDefault(Locale.US); // Controlled environment baseline (L1)
    }

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(defaultLocale);
    }

    // ---------------------------------------------------------------------
    // PART A: Date format conversion  (CF1 - CF9)
    // ---------------------------------------------------------------------

    // Converts a date from one format to another: parseDate, then getDesiredFormat
    private static String convert(String date, DateFormats from, DateFormats to) {
        return DateHelper.getDesiredFormat(to, DateHelper.parseDate(date, from));
    }

    // Invalid input must not come out as a dd/MM/yyyy date
    private static void assertNotConvertedToDate(String result) {
        assertFalse(result.matches("\\d{2}/\\d{2}/\\d{4}"), "invalid input was converted to the date " + result);
    }

    // CF1: [S1: yyyy-MM-dd, T1: dd/MM/yyyy, V1: ordinary date, L1] -> case-study example
    @Test
    void CF1_isoToSlash_ordinaryDate() {
        assertEquals("15/03/2024", convert("2024-03-15", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY));
    }

    // CF2: [S2: dd/MM/yyyy, T2: yyyy-MM-dd, V1: ordinary date, L1] -> reverse direction
    @Test
    void CF2_slashToIso_ordinaryDate() {
        assertEquals("2024-03-15", convert("15/03/2024", DateFormats.S_DDMMYYYY, DateFormats.D_YYYYMMDD));
    }

    // CF3: [S1: yyyy-MM-dd, T3: dd-MMM-yyyy, V1: ordinary date, L1]
    @Test
    void CF3_isoToMonthName_ordinaryDate() {
        assertEquals("15-Mar-2024", convert("2024-03-15", DateFormats.D_YYYYMMDD, DateFormats.D_DDMMYYYY_N));
    }

    // CF4: [S3: dd-MMM-yyyy, T2: yyyy-MM-dd, V2: leap day, L1] [boundary]
    @Test
    void CF4_monthNameToIso_leapDay() {
        assertEquals("2024-02-29", convert("29-Feb-2024", DateFormats.D_DDMMYYYY_N, DateFormats.D_YYYYMMDD));
    }

    // CF5: [S2: dd/MM/yyyy, T3: dd-MMM-yyyy, V3: last day of the year, L1] [boundary]
    @Test
    void CF5_slashToMonthName_lastDayOfYear() {
        assertEquals("31-Dec-2025", convert("31/12/2025", DateFormats.S_DDMMYYYY, DateFormats.D_DDMMYYYY_N));
    }

    // CF6: [S3: dd-MMM-yyyy, T1: dd/MM/yyyy, V1: ordinary date, L2: Locale.CANADA]
    @Test
    @Tag("observed-failure")
    void CF6_monthNameToSlash_canadaLocale() {
        Locale.setDefault(Locale.CANADA);
        assertEquals("15/03/2024", convert("15-Mar-2024", DateFormats.D_DDMMYYYY_N, DateFormats.S_DDMMYYYY));
    }

    // CF7: [V4: impossible date 29 Feb 2023] [error] -> must not be converted to a date
    @Test
    @Tag("observed-failure")
    void CF7_impossibleDate_error_notConverted() {
        assertNotConvertedToDate(convert("2023-02-29", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY));
    }

    // CF8: [V5: malformed text] [error] -> must not be converted to a date
    @Test
    @Tag("observed-failure")
    void CF8_malformedText_error_notConverted() {
        assertNotConvertedToDate(convert("bad-date", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY));
    }

    // CF9: [V6: dd/MM/yyyy text given with source format yyyy-MM-dd] [error] -> must not be converted to a date
    @Test
    @Tag("observed-failure")
    void CF9_wrongSourcePattern_error_notConverted() {
        assertNotConvertedToDate(convert("15/03/2024", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY));
    }

    // ---------------------------------------------------------------------
    // PART B: Days / hours / minutes between two dates
    // M1: getDaysBetweenTwoDate  (TF1 - TF9)
    // ---------------------------------------------------------------------

    // TF1: [O1: old is malformed] [error] -> returns null
    @Test
    void TF1_invalidOldDate_error_returnsNull() {
        assertNull(DateHelper.getDaysBetweenTwoDate("bad-date", "15/05/2026", DateFormats.S_DDMMYYYY));
    }

    // TF2: [N1: newDate is malformed] [error] -> returns null
    @Test
    void TF2_invalidNewDate_error_returnsNull() {
        assertNull(DateHelper.getDaysBetweenTwoDate("10/05/2026", "bad-date", DateFormats.S_DDMMYYYY));
    }

    // TF3: [N3: newDate format does not match enum] [error] -> returns null
    @Test
    void TF3_formatMismatch_error_returnsNull() {
        assertNull(DateHelper.getDaysBetweenTwoDate("10/05/2026", "2026-05-15", DateFormats.S_DDMMYYYY));
    }

    // TF4: [O3: old == newDate, N2, F1] [single] -> returns 0L
    @Test
    void TF4_sameDates_single_returnsZero() {
        Long actual = DateHelper.getDaysBetweenTwoDate("15/05/2026", "15/05/2026", DateFormats.S_DDMMYYYY);
        assertEquals(0L, actual);
    }

    // TF5: [O2: old < newDate, N2, F1: S_DDMMYYYY, L1: Locale.US] -> returns negative days
    @Test
    void TF5_earlierOldDate_slashFormat_returnsNegativeDiff() {
        Long actual = DateHelper.getDaysBetweenTwoDate("10/05/2026", "15/05/2026", DateFormats.S_DDMMYYYY);
        assertEquals(-5L, actual);
    }

    // TF6: [O4: old > newDate, N2, F2: D_DDMMMYYYY, L1: Locale.US] -> returns positive days
    @Test
    void TF6_laterOldDate_monthNameFormat_returnsPositiveDiff() {
        Long actual = DateHelper.getDaysBetweenTwoDate("20-May-2026", "13-May-2026", DateFormats.D_DDMMYYYY_N);
        assertEquals(7L, actual);
    }

    // TF7: [O2: old < newDate (leap year boundary), N2, F2, L1: Locale.US] -> returns -2L
    @Test
    void TF7_leapYearBoundary_monthNameFormat_returnsNegativeTwo() {
        Long actual = DateHelper.getDaysBetweenTwoDate("28-Feb-2024", "01-Mar-2024", DateFormats.D_DDMMYYYY_N);
        assertEquals(-2L, actual);
    }

    // TF8: [O2: old < newDate, N2, F3: D_YYYYMMDDHHMMA, L1: Locale.US] -> succeeds under en_US
    @Test
    void TF8_dateTimeAmPm_usLocale_returnsNegativeEight() {
        Locale.setDefault(Locale.US);
        Long actual = DateHelper.getDaysBetweenTwoDate(
                "2026-05-10, 08:00AM", "2026-05-18, 08:00AM", DateFormats.D_YYYYMMDDHHMMA);
        assertEquals(-8L, actual);
    }

    // TF9: [O4: old > newDate, N2, F3: D_YYYYMMDDHHMMA, L2: Locale.CANADA] -> exposes default-locale defect
    @Test
    @Tag("observed-failure")
    void TF9_dateTimeAmPm_canadaLocale_exposesLocaleDefect() {
        Locale.setDefault(Locale.CANADA);
        Long actual = DateHelper.getDaysBetweenTwoDate(
                "2026-05-20, 10:00AM", "2026-05-15, 10:00AM", DateFormats.D_YYYYMMDDHHMMA);
        assertEquals(5L, actual);
    }

    
    // ---------------------------------------------------------------------
    // M2: getHoursBetweenTwoDate  (TF10, TF14)
    // ---------------------------------------------------------------------

    // TF10: [M2, O1: old is malformed] [error] -> returns null
    @Test
    void TF10_hours_invalidOldDate_error_returnsNull() {
        assertNull(DateHelper.getHoursBetweenTwoDate("bad-date", "15/05/2026", DateFormats.S_DDMMYYYY));
    }

    // TF14: [M2, O2: old < newDate (same day, AM -> PM), N2, F3: D_YYYYMMDDHHMMA, L1: Locale.US] -> -2 hours
    @Test
    void TF14_hours_sameDayAmToPm_usLocale_returnsNegativeTwo() {
        Long actual = DateHelper.getHoursBetweenTwoDate(
                "2026-05-10, 11:00AM", "2026-05-10, 01:00PM", DateFormats.D_YYYYMMDDHHMMA);
        assertEquals(-2L, actual);
    }

    // ---------------------------------------------------------------------
    // M3: getMinutesBetweenTwoDates  (TF16, TF20)
    // ---------------------------------------------------------------------

    // TF16: [M3, N1: newDate is malformed] [error] -> returns null
    @Test
    void TF16_minutes_invalidNewDate_error_returnsNull() {
        assertNull(DateHelper.getMinutesBetweenTwoDates("10/05/2026", "bad-date", DateFormats.S_DDMMYYYY));
    }

    // TF20: [M3, O2: old < newDate (same hour), N2, F3: D_YYYYMMDDHHMMA, L1: Locale.US] -> -45 minutes
    @Test
    void TF20_minutes_sameHour_usLocale_returnsNegativeFortyFive() {
        Long actual = DateHelper.getMinutesBetweenTwoDates(
                "2026-05-10, 08:00AM", "2026-05-10, 08:45AM", DateFormats.D_YYYYMMDDHHMMA);
        assertEquals(-45L, actual);
    }

}