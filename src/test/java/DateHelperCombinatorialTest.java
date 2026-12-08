import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Locale;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.fastaccess.tfl.helper.DateHelper;
import com.fastaccess.tfl.helper.DateHelper.DateFormats;

public class DateHelperCombinatorialTest {

    // =========================================================================
    // PART A: Date format conversion (the case study: "Convert dates between
    // different formats (YYYY-MM-DD to DD/MM/YYYY)").
    // A conversion is parseDate(date, from) followed by getDesiredFormat(to, result).
    //
    // Combinatorial model (3 parameters x 3 values each):
    //   - from (source format): {iso "yyyy-MM-dd", slash "dd/MM/yyyy", monthName "dd-MMM-yyyy"}
    //   - to   (target format): {slash, iso, monthName}
    //   - date (value):         {ordinary 15 Mar 2024, leapDay 29 Feb 2024, yearEnd 31 Dec 2025}
    //   Locale is fixed to Locale.US for these tests (month names depend on the locale;
    //   the locale is modelled in the Category-Partition suite).
    //
    // Test set: 2-way (pairwise), CC1 - CC9 cover all 27 pairs (3 x 3 x 3 pairs)
    //   instead of all 3^3 = 27 combinations.
    // =========================================================================

    // Converts a date from one format to another under Locale.US
    private static String convert(String date, DateFormats from, DateFormats to) {
        Locale saved = Locale.getDefault();
        Locale.setDefault(Locale.US);
        try {
            return DateHelper.getDesiredFormat(to, DateHelper.parseDate(date, from));
        } finally {
            Locale.setDefault(saved);
        }
    }

    @Test
    public void CC1_fromIso_toSlash_ordinary() {
        assertEquals("15/03/2024", convert("2024-03-15", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY));
    }

    @Test
    public void CC2_fromIso_toIso_leapDay() {
        assertEquals("2024-02-29", convert("2024-02-29", DateFormats.D_YYYYMMDD, DateFormats.D_YYYYMMDD));
    }

    @Test
    public void CC3_fromIso_toMonthName_yearEnd() {
        assertEquals("31-Dec-2025", convert("2025-12-31", DateFormats.D_YYYYMMDD, DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void CC4_fromSlash_toSlash_leapDay() {
        assertEquals("29/02/2024", convert("29/02/2024", DateFormats.S_DDMMYYYY, DateFormats.S_DDMMYYYY));
    }

    @Test
    public void CC5_fromSlash_toIso_yearEnd() {
        assertEquals("2025-12-31", convert("31/12/2025", DateFormats.S_DDMMYYYY, DateFormats.D_YYYYMMDD));
    }

    @Test
    public void CC6_fromSlash_toMonthName_ordinary() {
        assertEquals("15-Mar-2024", convert("15/03/2024", DateFormats.S_DDMMYYYY, DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void CC7_fromMonthName_toSlash_yearEnd() {
        assertEquals("31/12/2025", convert("31-Dec-2025", DateFormats.D_DDMMYYYY_N, DateFormats.S_DDMMYYYY));
    }

    @Test
    public void CC8_fromMonthName_toIso_ordinary() {
        assertEquals("2024-03-15", convert("15-Mar-2024", DateFormats.D_DDMMYYYY_N, DateFormats.D_YYYYMMDD));
    }

    @Test
    public void CC9_fromMonthName_toMonthName_leapDay() {
        assertEquals("29-Feb-2024", convert("29-Feb-2024", DateFormats.D_DDMMYYYY_N, DateFormats.D_DDMMYYYY_N));
    }

    // =========================================================================
    // PART B: Days / hours / minutes between two dates.
    // Combinatorial model (4 parameters x 3 values each):
    //   - old:         {oldEarlier, oldLater, oldInvalid}
    //   - newDate:     {newSameBase, newShifted, newInvalid}
    //   - dateFormats: {fmtSlash, fmtMonthName, fmtDashDateTime}
    //   - method:      {days, hours, minutes}
    //       days    = getDaysBetweenTwoDate(String old, String newDate, DateFormats dateFormats)
    //       hours   = getHoursBetweenTwoDate(String old, String newDate, DateFormats dateFormats)
    //       minutes = getMinutesBetweenTwoDates(String old, String newDate, DateFormats dateFormats)
    //   Locale is NOT fixed here (runs with the machine default locale).
    //
    // Test set: 2-way (pairwise) over all 4 parameters: 9 tests (L9 orthogonal
    //   array) cover all 54 pairs instead of all 3^4 = 81 combinations.
    //   Expected: days as given; hours = days x 24; minutes = days x 1440; invalid date -> null
    // =========================================================================

    @Test
    public void TC1_oldEarlier_newSameBase_fmtSlash() {
        assertEquals(-5L, DateHelper.getDaysBetweenTwoDate(
                "10/05/2026", "15/05/2026", DateFormats.S_DDMMYYYY));
    }

    @Test
    @Tag("observed-failure")
    public void TC2_oldLater_newShifted_fmtDashDateTime() {
        assertEquals(7L, DateHelper.getDaysBetweenTwoDate(
                "2026-05-25, 10:00AM", "2026-05-18, 10:00AM", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC3_oldInvalid_newInvalid_fmtMonthName() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "bad-date", "bad-date", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void TC4_hours_oldEarlier_newShifted_fmtMonthName() {
        assertEquals(-192L, DateHelper.getHoursBetweenTwoDate(
                "10-May-2026", "18-May-2026", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void TC5_hours_oldLater_newInvalid_fmtSlash() {
        assertNull(DateHelper.getHoursBetweenTwoDate(
                "20/05/2026", "bad-date", DateFormats.S_DDMMYYYY));
    }

    @Test
    public void TC6_hours_oldInvalid_newSameBase_fmtDashDateTime() {
        assertNull(DateHelper.getHoursBetweenTwoDate(
                "bad-date", "2026-05-15, 10:00AM", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC7_minutes_oldEarlier_newInvalid_fmtDashDateTime() {
        assertNull(DateHelper.getMinutesBetweenTwoDates(
                "2026-05-10, 08:00AM", "bad-date", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC8_minutes_oldLater_newSameBase_fmtMonthName() {
        assertEquals(7200L, DateHelper.getMinutesBetweenTwoDates(
                "20-May-2026", "15-May-2026", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void TC9_minutes_oldInvalid_newShifted_fmtSlash() {
        assertNull(DateHelper.getMinutesBetweenTwoDates(
                "bad-date", "18/05/2026", DateFormats.S_DDMMYYYY));
    }

}
