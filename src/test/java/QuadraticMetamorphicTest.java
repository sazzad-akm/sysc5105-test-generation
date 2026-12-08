import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// Metamorphic tests for Quadratic.solveQuadratic(a, b, c)
public class QuadraticMetamorphicTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream capturedOut;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    // Runs solveQuadratic and parses roots into an order-independent Set (tolerant oracle)
    private Set<String> solveRoots(double a, double b, double c) throws NotEnoughPrecisionException {
        capturedOut.reset();
        Quadratic.solveQuadratic(a, b, c);
        Set<String> roots = new HashSet<>();
        for (String line : capturedOut.toString(StandardCharsets.UTF_8).split("\\R")) {
            String t = line.trim();
            if (t.startsWith("x1 = ") || t.startsWith("x2 = ")) {
                String val = t.substring(5).trim();
                roots.add("-0".equals(val) ? "0" : val);
            }
        }
        return roots;
    }

    // Runs solveQuadratic and parses every printed root ("3", "-1.5", "2i", "-i", "1 + 2i", "1 - i")
    // into a number pair {real, imaginary}, so roots can be compared within a tolerance
    private List<double[]> solveRootValues(double a, double b, double c) throws NotEnoughPrecisionException {
        List<double[]> values = new ArrayList<>();
        for (String r : solveRoots(a, b, c)) {
            values.add(parseRoot(r));
        }
        return values;
    }

    private static double[] parseRoot(String s) {
        if (!s.endsWith("i")) {
            return new double[] { Double.parseDouble(s), 0.0 };
        }
        String body = s.substring(0, s.length() - 1);
        double real = 0.0;
        String imag = body;
        int plus = body.lastIndexOf(" + ");
        int minus = body.lastIndexOf(" - ");
        int split = Math.max(plus, minus);
        if (split > 0) {
            real = Double.parseDouble(body.substring(0, split).trim());
            imag = (split == minus ? "-" : "") + body.substring(split + 3).trim();
        }
        double im = imag.isEmpty() ? 1.0 : imag.equals("-") ? -1.0 : Double.parseDouble(imag);
        return new double[] { real, im };
    }

    // Two roots are equal if real and imaginary parts differ by at most 1e-9 (relative for big values)
    private static boolean close(double[] x, double[] y) {
        return Math.abs(x[0] - y[0]) <= 1e-9 * Math.max(1.0, Math.abs(x[0]))
                && Math.abs(x[1] - y[1]) <= 1e-9 * Math.max(1.0, Math.abs(x[1]));
    }

    // Checks that both lists contain the same roots (any order, within the tolerance)
    private static void assertSameRoots(List<double[]> expected, List<double[]> actual) {
        assertEquals(expected.size(), actual.size(), "number of roots");
        for (double[] e : expected) {
            assertTrue(actual.stream().anyMatch(v -> close(e, v)),
                    "missing root " + e[0] + " + " + e[1] + "i");
        }
    }

    // Source/Seed Test: Verifies baseline inputs across 3 root categories
    // (2 distinct real, 1 repeated real, 2 complex) before applying MR1-MR5.
    @Test
    void seed_realComplexAndRepeated() throws Exception {
        assertEquals(2, solveRoots(1.0, -5.0, 6.0).size());
        assertEquals(1, solveRoots(1.0, 4.0, 4.0).size());
        assertEquals(2, solveRoots(1.0, 2.0, 5.0).size());
    }

    // MR1 (Positive Scaling): Multiplying all coefficients (a, b, c) by a positive
    // constant k > 0 produces an equivalent equation with identical roots (no oracle needed).
    @Test
    void mr1_positiveScaling() throws Exception {
        assertEquals(solveRoots(1.0, -5.0, 6.0), solveRoots(3.0, -15.0, 18.0));
    }

    // MR2a (Coefficient Negation - Real Roots): Multiplying (a, b, c) by -1 preserves
    // identical real roots (2, 3) regardless of root ordering.
    @Test
    void mr2a_negationRealRoots() throws Exception {
        assertEquals(solveRoots(1.0, -5.0, 6.0), solveRoots(-1.0, 5.0, -6.0));
    }
 
    // MR2b (Coefficient Negation - Complex Roots): Negating (a, b, c) preserves the
    // same complex roots (-1 ± 2i), exposing Defect 2 where a < 0 yields "-1 + -2i".    
    @Test
    @Tag("observed-failure")
    void mr2b_negationComplexRoots() throws Exception {
        assertEquals(solveRoots(1.0, 2.0, 5.0), solveRoots(-1.0, -2.0, -5.0));
    }

    // MR3 (Horizontal Shift): Substituting x -> (x - d) transforms (a, b, c) into
    // (a, b - 2ad, ad^2 - bd + c) and shifts every root r to (r + d).
    @Test
    void mr3_horizontalShift() throws Exception {
        double a = 1.0, b = -5.0, c = 6.0, d = 2.0;
        Set<String> expected = new HashSet<>();
        for (String r : solveRoots(a, b, c)) {
            expected.add(String.valueOf(Math.round(Double.parseDouble(r) + d)));
        }
        assertEquals(expected, solveRoots(a, b - 2 * a * d, a * d * d - b * d + c));
    }

    // MR4 (Reciprocal Roots): Reversing coefficients (a, b, c) -> (c, b, a) inverts
    // every non-zero root r to 1/r (verified within 1e-6 tolerance for Newton's method).
    @Test
    void mr4_reciprocalRoots() throws Exception {
        Set<String> y = solveRoots(1.0, -5.0, 6.0);
        Set<String> q = solveRoots(6.0, -5.0, 1.0);
        assertEquals(y.size(), q.size());
        for (String r : y) {
            double inv = 1.0 / Double.parseDouble(r);
            assertTrue(q.stream().mapToDouble(Double::parseDouble).anyMatch(v -> Math.abs(inv - v) <= 1e-6));
        }
    }

    // MR1b (Positive Scaling - Complex Roots): MR1 applied to an equation with complex roots.
    // Multiplying (a, b, c) by k = 3 gives the same complex roots (-1 +- 2i).
    // Added because mutants were alive: no passing MR compared complex root values (seed only counts roots).
    @Test
    void mr1b_positiveScalingComplexRoots() throws Exception {
        assertEquals(solveRoots(1.0, 2.0, 5.0), solveRoots(3.0, 6.0, 15.0));
    }

    // MR3b (Horizontal Shift - Complex Roots): MR3 applied to complex roots. Shifting by d = 1
    // moves the roots +-i (real part 0) to 1 +- i (real part not 0).
    // Added because mutants were alive: the printed form of a complex root (real part 0 or not) was never checked.
    @Test
    void mr3b_horizontalShiftComplexRoots() throws Exception {
        double a = 1.0, b = 0.0, c = 1.0, d = 1.0;
        List<double[]> expected = new ArrayList<>();
        for (double[] r : solveRootValues(a, b, c)) {
            expected.add(new double[] { r[0] + d, r[1] });
        }
        assertSameRoots(expected, solveRootValues(a, b - 2 * a * d, a * d * d - b * d + c));
    }

    // MR3c (Horizontal Shift - Widely Separated Roots): MR3 with a source equation whose roots
    // differ greatly in size (about -1e-8 and -1e8), where round-off error is a risk (README:
    // "Loss of precision due to round-off error ... is detected"). Shifting by d = 1 must move
    // both roots by +1 (compared within a small relative tolerance).
    // Added because mutants were alive: all source equations had small coefficients, so precision was never stressed.
    @Test
    void mr3c_horizontalShiftWidelySeparatedRoots() throws Exception {
        double a = 1.0, b = 1e8, c = 1.0, d = 1.0;
        List<double[]> expected = new ArrayList<>();
        for (double[] r : solveRootValues(a, b, c)) {
            expected.add(new double[] { r[0] + d, r[1] });
        }
        assertSameRoots(expected, solveRootValues(a, b - 2 * a * d, a * d * d - b * d + c));
    }

    // MR5 (Root Scaling): Substituting x -> x / k transforms (a, b, c) into (a, k*b, k*k*c)
    // and multiplies every root r by k. With k = 2 the complex roots +-i become +-2i.
    // Added because mutants were alive: no MR changed the imaginary part (1 -> 2) of complex roots.
    @Test
    void mr5_rootScalingComplexRoots() throws Exception {
        double a = 1.0, b = 0.0, c = 1.0, k = 2.0;
        List<double[]> expected = new ArrayList<>();
        for (double[] r : solveRootValues(a, b, c)) {
            expected.add(new double[] { r[0] * k, r[1] * k });
        }
        assertSameRoots(expected, solveRootValues(a, k * b, k * k * c));
    }
}
