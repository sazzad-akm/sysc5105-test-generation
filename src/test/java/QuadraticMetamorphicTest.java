import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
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

    // Source/Seed Test: Verifies baseline inputs across 3 root categories
    // (2 distinct real, 1 repeated real, 2 complex) before applying MR1-MR4.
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
}