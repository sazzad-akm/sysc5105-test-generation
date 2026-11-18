import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.fastaccess.tfl.helper.DateHelper;
import com.fastaccess.tfl.helper.DateHelper.DateFormats;

/**
 * Metamorphic (black-box) tests for the DateHelper conversion
 * (parseDate + getDesiredFormat to dd/MM/yyyy).
 * Metamorphic relations and seed generation are taken from datehelper-metamorphic.md.
 *
 * Procedure (lecture, slide 52):
 *   1. generate random seeds x1..xn (valid yyyy-MM-dd dates)
 *   2. morph each seed with Ri to get follow-ups p1..pn
 *   3. execute the program on xi and pi, giving outputs yi and qi
 *   4. if Ro(yi, qi) does not hold, the test fails
 *
 * MR1 Format independence  p = same date in another input format   q = y
 * MR2 400-year cycle       p = x with year + 400                    q = y with year + 400
 * MR3 Order                p = the next calendar day after x        time(q) > time(y)
 *
 * 10 seeds x 3 MRs = 30 test cases.
 */
public class DateHelperMetamorphicTest {

    private static final int N = 10;                 // number of random seeds
    private static final long RANDOM_SEED = 5105;    // fixed, so runs are reproducible

    private static final String[] MONTHS =
            {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    /** Alternative input formats used by MR1, chosen in turn for each seed. */
    private static final DateFormats[] ALTERNATIVE_FORMATS = {
            DateFormats.D_DDMMYYYY_N,   // dd-MMM-yyyy
            DateFormats.S_DDMMYYYY,     // dd/MM/yyyy
            DateFormats.S_YYYYMMDD,     // yyyy/MM/dd
            DateFormats.D_DDMMYYYY      // dd-MM-yyyy
    };

    private final Locale originalLocale = Locale.getDefault();

    // Spec G3: month names are in English
    @BeforeEach
    void fixLocale() {
        Locale.setDefault(Locale.US);
    }

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(originalLocale);
    }

    // ------------------------------------------------------------------
    // Seed generation (step 1)
    // ------------------------------------------------------------------

    /** Seeds: (index, yyyy-MM-dd, year, month, day); valid dates with years 1600-2400. */
    static Stream<Arguments> seeds() {
        Random random = new Random(RANDOM_SEED);
        List<Arguments> seeds = new ArrayList<>();
        for (int i = 1; i <= N; i++) {
            int year = 1600 + random.nextInt(801);
            int month = 1 + random.nextInt(12);
            int day = 1 + random.nextInt(daysInMonth(year, month));
            seeds.add(Arguments.of(i, iso(year, month, day), year, month, day));
        }
        return seeds.stream();
    }

    // ------------------------------------------------------------------
    // Metamorphic relations (steps 2-4)
    // ------------------------------------------------------------------

    // MR1 Format independence: the same date written in another format converts to the same result
    @ParameterizedTest(name = "seed {0}: {1}")
    @MethodSource("seeds")
    void mr1_formatIndependence(int i, String x, int year, int month, int day) {
        String y = convertSeed(x);

        DateFormats format = ALTERNATIVE_FORMATS[(i - 1) % ALTERNATIVE_FORMATS.length];
        String p = write(format, year, month, day);
        String q = convert(p, format);

        assertEquals(y, q, "MR1 violated: seed " + x + " -> " + y
                + ", follow-up " + p + " (" + format.getDateFormat() + ") -> " + q);
    }

    // MR2 400-year cycle: the same day and month 400 years later converts to the same result, year + 400
    @ParameterizedTest(name = "seed {0}: {1}")
    @MethodSource("seeds")
    void mr2_fourHundredYearCycle(int i, String x, int year, int month, int day) {
        String y = convertSeed(x);

        String p = iso(year + 400, month, day);
        String q = convert(p, DateFormats.D_YYYYMMDD);

        String expected = y.substring(0, 6) + String.format("%04d", Integer.parseInt(y.substring(6)) + 400);
        assertEquals(expected, q, "MR2 violated: seed " + x + " -> " + y + ", follow-up " + p + " -> " + q);
    }

    // MR3 Order: the next calendar day is a later point in time
    @ParameterizedTest(name = "seed {0}: {1}")
    @MethodSource("seeds")
    void mr3_order(int i, String x, int year, int month, int day) {
        long y = DateHelper.parseDate(x, DateFormats.D_YYYYMMDD);
        assumeTrue(y != 0, "seed rejected (parseDate returned 0): MR not applicable");

        String p = nextDay(year, month, day);
        long q = DateHelper.parseDate(p, DateFormats.D_YYYYMMDD);

        assertNotEquals(0L, q, "MR3: valid follow-up " + p + " was rejected");
        assertTrue(q > y, "MR3 violated: seed " + x + " -> " + y + ", next day " + p + " -> " + q);
    }

    // ------------------------------------------------------------------
    // Running the program
    // ------------------------------------------------------------------

    /** Converts a seed; if the seed is rejected, the MR is not applicable and the test is skipped. */
    private static String convertSeed(String x) {
        long time = DateHelper.parseDate(x, DateFormats.D_YYYYMMDD);
        assumeTrue(time != 0, "seed rejected (parseDate returned 0): MR not applicable");
        return DateHelper.getDesiredFormat(DateFormats.S_DDMMYYYY, time);
    }

    /** Converts a follow-up date written in the given format to dd/MM/yyyy; a rejected follow-up fails. */
    private static String convert(String date, DateFormats format) {
        long time = DateHelper.parseDate(date, format);
        assertNotEquals(0L, time, "valid follow-up " + date + " was rejected");
        return DateHelper.getDesiredFormat(DateFormats.S_DDMMYYYY, time);
    }

    // ------------------------------------------------------------------
    // Calendar helpers (test side, from the spec's rules G2 and G4)
    // ------------------------------------------------------------------

    private static boolean isLeap(int year) {
        return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
    }

    private static int daysInMonth(int year, int month) {
        switch (month) {
            case 2:  return isLeap(year) ? 29 : 28;
            case 4: case 6: case 9: case 11: return 30;
            default: return 31;
        }
    }

    private static String iso(int year, int month, int day) {
        return String.format("%04d-%02d-%02d", year, month, day);
    }

    private static String nextDay(int year, int month, int day) {
        day++;
        if (day > daysInMonth(year, month)) {
            day = 1;
            month++;
            if (month > 12) {
                month = 1;
                year++;
            }
        }
        return iso(year, month, day);
    }

    /** Writes a date in one of the alternative input formats. */
    private static String write(DateFormats format, int year, int month, int day) {
        switch (format) {
            case D_DDMMYYYY_N: return String.format("%02d-%s-%04d", day, MONTHS[month - 1], year);
            case S_DDMMYYYY:   return String.format("%02d/%02d/%04d", day, month, year);
            case S_YYYYMMDD:   return String.format("%04d/%02d/%02d", year, month, day);
            case D_DDMMYYYY:   return String.format("%02d-%02d-%04d", day, month, year);
            default: throw new IllegalArgumentException("unsupported format " + format);
        }
    }
}
