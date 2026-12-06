import static org.junit.jupiter.api.Assertions.*;

import com.fastaccess.tfl.helper.DateHelper;
import com.fastaccess.tfl.helper.DateHelper.DateFormats;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// Metamorphic tests for DateHelper.getDaysBetweenTwoDate(old, newDate, dateFormats)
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
}