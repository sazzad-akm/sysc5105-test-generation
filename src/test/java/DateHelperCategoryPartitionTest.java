import com.fastaccess.tfl.helper.DateHelper;
import com.fastaccess.tfl.helper.DateHelper.DateFormats;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Category-Partition Test Suite for DateHelper.getDaysBetweenTwoDate(String old, String newDate, DateFormats dateFormats).
 *
 * 1. Parameters & Environment:
 *    - Parameters: old (String), newDate (String), dateFormats (DateFormats)
 *    - Environment: Locale.getDefault() (JVM default locale affecting AM/PM symbol parsing)
 *
 * 2. Characteristics, Blocks & Constraints:
 *    - old (Start Date):
 *        O1: Malformed / unparseable string       [error]               -> returns null (tested once)
 *        O2: Valid date earlier than newDate      [property validDates]
 *        O3: Valid date equal to newDate          [single]              -> returns 0L (tested once)
 *        O4: Valid date later than newDate        [property validDates]
 *    - newDate (End Date):
 *        N1: Malformed / unparseable string       [error]               -> returns null (tested once)
 *        N2: Valid date matching dateFormats      [if validDates]
 *        N3: Valid date in wrong format pattern   [error]               -> returns null (tested once)
 *    - dateFormats (Enum):
 *        F1: Slash date (S_DDMMYYYY: "dd/MM/yyyy")            [property noAmPm]
 *        F2: Month-name date (D_DDMMMYYYY: "dd-MMM-yyyy")     [property noAmPm]
 *        F3: 12-hour datetime (D_YYYYMMDDHHMMA: "yyyy-MM-dd, hh:mma") [property hasAmPm]
 *    - Locale (Environment):
 *        L1: Locale.US (en_US - parses "AM"/"PM")
 *        L2: Locale.CANADA (en_CA - expects "a.m."/"p.m.")    [if hasAmPm]
 *
 * 3. Pruned Test Frames (9 Feasible Frames vs. 27 Unconstrained Combinations):
 *    - TF1: (O1) [error]          -> ("bad-date", "15/05/2026", S_DDMMYYYY)       => null
 *    - TF2: (N1) [error]          -> ("10/05/2026", "bad-date", S_DDMMYYYY)       => null
 *    - TF3: (N3) [error]          -> ("10/05/2026", "2026-05-15", S_DDMMYYYY)     => null
 *    - TF4: (O3, N2, F1) [single] -> ("15/05/2026", "15/05/2026", S_DDMMYYYY)     => 0L
 *    - TF5: (O2, N2, F1, L1)      -> ("10/05/2026", "15/05/2026", S_DDMMYYYY)     => -5L
 *    - TF6: (O4, N2, F2, L1)      -> ("20-May-2026", "13-May-2026", D_DDMMMYYYY)  => 7L
 *    - TF7: (O2, N2, F2, L1)      -> ("28-Feb-2024", "01-Mar-2024", D_DDMMMYYYY)  => -2L
 *    - TF8: (O2, N2, F3, L1)      -> ("2026-05-10, 08:00AM", "2026-05-18, 08:00AM", D_YYYYMMDDHHMMA) => -8L
 *    - TF9: (O4, N2, F3, L2)      -> ("2026-05-20, 10:00AM", "2026-05-15, 10:00AM", D_YYYYMMDDHHMMA) => 5L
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
}