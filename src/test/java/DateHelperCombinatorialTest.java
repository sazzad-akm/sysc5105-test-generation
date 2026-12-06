import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.fastaccess.tfl.helper.DateHelper;
import com.fastaccess.tfl.helper.DateHelper.DateFormats;

public class DateHelperCombinatorialTest {

 // =========================================================================
    // 2-Way (Pairwise) Test Suite: TC1 - TC9 (Covers all 27 pairs)
    /**
     * Although DateHelper contains 16 utility methods in total, only three accept
     * 3 independent parameters (old, newDate, dateFormats), making them suitable
     * for comparing 2-way (pairwise, 9 tests) against 3-way (full combinatorial,
     * 27 tests) testing:
     *   - getDaysBetweenTwoDate(String old, String newDate, DateFormats dateFormats)
     *   - getHoursBetweenTwoDate(String old, String newDate, DateFormats dateFormats)
     *   - getMinutesBetweenTwoDates(String old, String newDate, DateFormats dateFormats)
     *
     * The remaining 13 methods take 0, 1, or 2 parameters and cannot form
     * 3-parameter triplets. Because these three methods share identical parsing
     * logic, this suite focuses on getDaysBetweenTwoDate as the representative
     * method using 3 representative values per parameter:
     *   - old:         {oldEarlier, oldLater, oldInvalid}
     *   - newDate:     {newSameBase, newShifted, newInvalid}
     *   - dateFormats: {fmtSlash, fmtMonthName, fmtDashDateTime}
     */
    // =========================================================================

    @Test
    public void TC1_oldEarlier_newSameBase_fmtSlash() {
        assertEquals(-5L, DateHelper.getDaysBetweenTwoDate(
                "10/05/2026", "15/05/2026", DateFormats.S_DDMMYYYY));
    }

    @Test
    @Tag("observed-failure")
    public void TC2_oldEarlier_newShifted_fmtDashDateTime() {
        assertEquals(-8L, DateHelper.getDaysBetweenTwoDate(
                "2026-05-10, 08:00AM", "2026-05-18, 08:00AM", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC3_oldEarlier_newInvalid_fmtMonthName() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "10-May-2026", "bad-date", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    @Tag("observed-failure")
    public void TC4_oldLater_newSameBase_fmtDashDateTime() {
        assertEquals(5L, DateHelper.getDaysBetweenTwoDate(
                "2026-05-20, 10:00AM", "2026-05-15, 10:00AM", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC5_oldLater_newShifted_fmtMonthName() {
        assertEquals(7L, DateHelper.getDaysBetweenTwoDate(
                "25-May-2026", "18-May-2026", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void TC6_oldLater_newInvalid_fmtSlash() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "20/05/2026", "bad-date", DateFormats.S_DDMMYYYY));
    }

    @Test
    public void TC7_oldInvalid_newSameBase_fmtMonthName() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "bad-date", "15-May-2026", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void TC8_oldInvalid_newShifted_fmtSlash() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "bad-date", "18/05/2026", DateFormats.S_DDMMYYYY));
    }

    @Test
    public void TC9_oldInvalid_newInvalid_fmtDashDateTime() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "bad-date", "bad-date", DateFormats.D_YYYYMMDDHHMMA));
    }

    // =========================================================================
    // PART 2: 3-WAY (FULL COMBINATORIAL) EXTENSION (TC10 - TC27)
    // Completes all 3^3 = 27 combinations
    // =========================================================================

    @Test
    @Tag("observed-failure")
    public void TC10_oldEarlier_newSameBase_fmtDashDateTime() {
        assertEquals(-5L, DateHelper.getDaysBetweenTwoDate(
                "2026-05-10, 08:00AM", "2026-05-15, 08:00AM", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC11_oldEarlier_newSameBase_fmtMonthName() {
        assertEquals(-5L, DateHelper.getDaysBetweenTwoDate(
                "10-May-2026", "15-May-2026", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void TC12_oldEarlier_newShifted_fmtSlash() {
        assertEquals(-8L, DateHelper.getDaysBetweenTwoDate(
                "10/05/2026", "18/05/2026", DateFormats.S_DDMMYYYY));
    }

    @Test
    public void TC13_oldEarlier_newShifted_fmtMonthName() {
        assertEquals(-8L, DateHelper.getDaysBetweenTwoDate(
                "10-May-2026", "18-May-2026", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void TC14_oldEarlier_newInvalid_fmtSlash() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "10/05/2026", "bad-date", DateFormats.S_DDMMYYYY));
    }

    @Test
    public void TC15_oldEarlier_newInvalid_fmtDashDateTime() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "2026-05-10, 08:00AM", "bad-date", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC16_oldLater_newSameBase_fmtSlash() {
        assertEquals(5L, DateHelper.getDaysBetweenTwoDate(
                "20/05/2026", "15/05/2026", DateFormats.S_DDMMYYYY));
    }

    @Test
    public void TC17_oldLater_newSameBase_fmtMonthName() {
        assertEquals(5L, DateHelper.getDaysBetweenTwoDate(
                "20-May-2026", "15-May-2026", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void TC18_oldLater_newShifted_fmtSlash() {
        assertEquals(7L, DateHelper.getDaysBetweenTwoDate(
                "25/05/2026", "18/05/2026", DateFormats.S_DDMMYYYY));
    }

    @Test
    @Tag("observed-failure")
    public void TC19_oldLater_newShifted_fmtDashDateTime() {
        assertEquals(7L, DateHelper.getDaysBetweenTwoDate(
                "2026-05-25, 10:00AM", "2026-05-18, 10:00AM", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC20_oldLater_newInvalid_fmtDashDateTime() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "2026-05-20, 10:00AM", "bad-date", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC21_oldLater_newInvalid_fmtMonthName() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "20-May-2026", "bad-date", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void TC22_oldInvalid_newSameBase_fmtSlash() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "bad-date", "15/05/2026", DateFormats.S_DDMMYYYY));
    }

    @Test
    public void TC23_oldInvalid_newSameBase_fmtDashDateTime() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "bad-date", "2026-05-15, 10:00AM", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC24_oldInvalid_newShifted_fmtDashDateTime() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "bad-date", "2026-05-18, 10:00AM", DateFormats.D_YYYYMMDDHHMMA));
    }

    @Test
    public void TC25_oldInvalid_newShifted_fmtMonthName() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "bad-date", "18-May-2026", DateFormats.D_DDMMYYYY_N));
    }

    @Test
    public void TC26_oldInvalid_newInvalid_fmtSlash() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "bad-date", "bad-date", DateFormats.S_DDMMYYYY));
    }

    @Test
    public void TC27_oldInvalid_newInvalid_fmtMonthName() {
        assertNull(DateHelper.getDaysBetweenTwoDate(
                "bad-date", "bad-date", DateFormats.D_DDMMYYYY_N));
    }
}