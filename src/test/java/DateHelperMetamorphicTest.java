import static org.junit.jupiter.api.Assertions.*;

import com.fastaccess.tfl.helper.DateHelper;
import com.fastaccess.tfl.helper.DateHelper.DateFormats;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// Metamorphic tests for DateHelper:
//   Part A: date format conversion (parseDate + getDesiredFormat)
//   Part B: getDaysBetweenTwoDate / getHoursBetweenTwoDate / getMinutesBetweenTwoDates (old, newDate, dateFormats)
public class DateHelperMetamorphicTest {

    private Locale savedLocale;

    @BeforeEach
    void setUp() {
        savedLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);
    }

    @AfterEach
    void tearDown() {
        Locale.setDefault(savedLocale);
    }

    // =========================================================================
    // PART A: Date format conversion (the case study: "Convert dates between
    // different formats (YYYY-MM-DD to DD/MM/YYYY)").
    // convert = parseDate(date, from) followed by getDesiredFormat(to, result).
    // No expected output is needed: each MR compares two conversions.
    // =========================================================================

    private static String convert(String date, DateFormats from, DateFormats to) {
        return DateHelper.getDesiredFormat(to, DateHelper.parseDate(date, from));
    }

    // Seed test for the conversion MRs: the source conversions give a result
    @Test
    void seed_conversion() {
        assertNotNull(convert("2024-03-15", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY));
        assertNotNull(convert("2024-02-29", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY));
    }

    // MRC1 (Round trip): converting A -> B and then B -> A gives the original text back
    // (an ordinary date and a leap day)
    @Test
    void mrC1_roundTrip() {
        String y1 = convert("2024-03-15", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY);
        assertEquals("2024-03-15", convert(y1, DateFormats.S_DDMMYYYY, DateFormats.D_YYYYMMDD));
        String y2 = convert("2024-02-29", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY);
        assertEquals("2024-02-29", convert(y2, DateFormats.S_DDMMYYYY, DateFormats.D_YYYYMMDD));
    }

    // MRC2 (Path independence): converting A -> B directly gives the same result as
    // converting A -> C -> B through a third format (month name)
    @Test
    void mrC2_pathIndependence() {
        String direct = convert("2025-12-31", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY);
        String viaMonthName = convert(
                convert("2025-12-31", DateFormats.D_YYYYMMDD, DateFormats.D_DDMMYYYY_N),
                DateFormats.D_DDMMYYYY_N, DateFormats.S_DDMMYYYY);
        assertEquals(direct, viaMonthName);
    }

    // MRC3 (Distance preserved): the number of days between two dates does not change
    // when both dates are converted to another format (across the leap day)
    @Test
    void mrC3_daysBetweenPreservedByConversion() {
        Long y = DateHelper.getDaysBetweenTwoDate("2024-02-28", "2024-03-01", DateFormats.D_YYYYMMDD);
        Long q = DateHelper.getDaysBetweenTwoDate(
                convert("2024-02-28", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY),
                convert("2024-03-01", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY),
                DateFormats.S_DDMMYYYY);
        assertNotNull(y);
        assertEquals(y, q);
    }

    // MRC4 (Round trip, impossible date): MRC1 applied to a date that does not exist
    // (29 February 2023); a round trip must not change the text
    @Test
    @Tag("observed-failure")
    void mrC4_roundTripImpossibleDate() {
        String y = convert("2023-02-29", DateFormats.D_YYYYMMDD, DateFormats.S_DDMMYYYY);
        assertEquals("2023-02-29", convert(y, DateFormats.S_DDMMYYYY, DateFormats.D_YYYYMMDD));
    }

    // =========================================================================
    // PART B: Days / hours / minutes between two dates
    // =========================================================================

    // Seed tests
    @Test
    void seed_validInputs() {
        assertNotNull(DateHelper.getDaysBetweenTwoDate("10/05/2026", "17/05/2026", DateFormats.S_DDMMYYYY));
        assertNotNull(DateHelper.getDaysBetweenTwoDate("05-May-2026", "20-May-2026", DateFormats.D_DDMMYYYY_N));
    }

    // MR1: Argument swap p = (d2, d1) negates result (q == -y)
    @Test
    void mr1_antiSymmetry() {
        Long y = DateHelper.getDaysBetweenTwoDate("10/05/2026", "17/05/2026", DateFormats.S_DDMMYYYY);
        Long q = DateHelper.getDaysBetweenTwoDate("17/05/2026", "10/05/2026", DateFormats.S_DDMMYYYY);
        assertEquals(-y, q);
    }

    // MR2: Shifting both dates by +14 days preserves result (q == y)
    @Test
    void mr2_additiveDateShift() {
        Long y = DateHelper.getDaysBetweenTwoDate("10/05/2026", "17/05/2026", DateFormats.S_DDMMYYYY);
        Long q = DateHelper.getDaysBetweenTwoDate("24/05/2026", "31/05/2026", DateFormats.S_DDMMYYYY);
        assertEquals(y, q);
    }

    // MR3: Interval additivity f(d1, d2) + f(d2, d3) == f(d1, d3)
    @Test
    void mr3_transitivity() {
        Long y12 = DateHelper.getDaysBetweenTwoDate("01-May-2026", "10-May-2026", DateFormats.D_DDMMYYYY_N);
        Long y23 = DateHelper.getDaysBetweenTwoDate("10-May-2026", "25-May-2026", DateFormats.D_DDMMYYYY_N);
        Long y13 = DateHelper.getDaysBetweenTwoDate("01-May-2026", "25-May-2026", DateFormats.D_DDMMYYYY_N);
        assertEquals(y13, y12 + y23);
    }

    // MR4a: Format equivalence under Locale.US (q == y)
    @Test
    void mr4a_formatEquivalenceUS() {
        Long y = DateHelper.getDaysBetweenTwoDate("10/05/2026", "17/05/2026", DateFormats.S_DDMMYYYY);
        Long q = DateHelper.getDaysBetweenTwoDate("10-May-2026", "17-May-2026", DateFormats.D_DDMMYYYY_N);
        assertEquals(y, q);
    }

    // MR4b: Format equivalence under Locale.CANADA exposes AM/PM parsing bug
    @Test
    @Tag("observed-failure")
    void mr4b_formatEquivalenceCanada() {
        Locale.setDefault(Locale.CANADA);
        Long y = DateHelper.getDaysBetweenTwoDate("10/05/2026", "17/05/2026", DateFormats.S_DDMMYYYY);
        Long q = DateHelper.getDaysBetweenTwoDate("2026-05-10, 09:00AM", "2026-05-17, 09:00AM", DateFormats.D_YYYYMMDDHHMMA);
        assertEquals(y, q);
    }

    
    // MR5: Unit relation days -> hours: same inputs, hours(d1, d2) == 24 * days(d1, d2)
    @Test
    void mr5_hoursEqualsDaysTimes24() {
        Long y = DateHelper.getDaysBetweenTwoDate("10/05/2026", "17/05/2026", DateFormats.S_DDMMYYYY);
        Long q = DateHelper.getHoursBetweenTwoDate("10/05/2026", "17/05/2026", DateFormats.S_DDMMYYYY);
        assertNotNull(y);
        assertEquals(Long.valueOf(24 * y), q);
    }

    // MR6: Unit relation hours -> minutes: same inputs, minutes(t1, t2) == 60 * hours(t1, t2)
    @Test
    void mr6_minutesEqualsHoursTimes60() {
        Long y = DateHelper.getHoursBetweenTwoDate("2026-05-10, 08:00AM", "2026-05-12, 11:00AM", DateFormats.D_YYYYMMDDHHMMA);
        Long q = DateHelper.getMinutesBetweenTwoDates("2026-05-10, 08:00AM", "2026-05-12, 11:00AM", DateFormats.D_YYYYMMDDHHMMA);
        assertNotNull(y);
        assertEquals(Long.valueOf(60 * y), q);
    }

    // MR7: Argument swap for hours p = (t2, t1) negates result (q == -y)
    @Test
    void mr7_hoursAntiSymmetry() {
        Long y = DateHelper.getHoursBetweenTwoDate("2026-05-10, 08:00AM", "2026-05-11, 02:00PM", DateFormats.D_YYYYMMDDHHMMA);
        Long q = DateHelper.getHoursBetweenTwoDate("2026-05-11, 02:00PM", "2026-05-10, 08:00AM", DateFormats.D_YYYYMMDDHHMMA);
        assertNotNull(y);
        assertEquals(Long.valueOf(-y), q);
    }

    // MR8: Shifting both times by +3 hours (crossing noon) preserves minutes (q == y)
    @Test
    void mr8_minutesTimeShift() {
        Long y = DateHelper.getMinutesBetweenTwoDates("2026-05-10, 08:15AM", "2026-05-10, 09:00AM", DateFormats.D_YYYYMMDDHHMMA);
        Long q = DateHelper.getMinutesBetweenTwoDates("2026-05-10, 11:15AM", "2026-05-10, 12:00PM", DateFormats.D_YYYYMMDDHHMMA);
        assertEquals(y, q);
    }

    // MR9: Interval additivity for hours h(d1, d2) + h(d2, d3) == h(d1, d3)
    @Test
    void mr9_hoursAdditivity() {
        Long y12 = DateHelper.getHoursBetweenTwoDate("01-May-2026", "04-May-2026", DateFormats.D_DDMMYYYY_N);
        Long y23 = DateHelper.getHoursBetweenTwoDate("04-May-2026", "20-May-2026", DateFormats.D_DDMMYYYY_N);
        Long y13 = DateHelper.getHoursBetweenTwoDate("01-May-2026", "20-May-2026", DateFormats.D_DDMMYYYY_N);
        assertNotNull(y12);
        assertNotNull(y23);
        assertEquals(y13, Long.valueOf(y12 + y23));
    }

}