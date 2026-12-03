import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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

    // Seed tests
    @Test
    void seed_realComplexAndRepeated() throws Exception {
        assertEquals(2, solveRoots(1.0, -5.0, 6.0).size());
        assertEquals(1, solveRoots(1.0, 4.0, 4.0).size());
        assertEquals(2, solveRoots(1.0, 2.0, 5.0).size());
    }

    // MR1: Positive scaling p = (k*a, k*b, k*c) preserves roots
    @Test
    void mr1_positiveScaling() throws Exception {
        assertEquals(solveRoots(1.0, -5.0, 6.0), solveRoots(3.0, -15.0, 18.0));
    }

    // MR2a: Coefficient negation on real roots preserves roots (ignores x1/x2 swap)
    @Test
    void mr2a_negationRealRoots() throws Exception {
        assertEquals(solveRoots(1.0, -5.0, 6.0), solveRoots(-1.0, 5.0, -6.0));
    }

    // MR2b: Coefficient negation on complex roots exposes negative imaginary sign defect
    @Test
    void mr2b_negationComplexRoots() throws Exception {
        assertEquals(solveRoots(1.0, 2.0, 5.0), solveRoots(-1.0, -2.0, -5.0));
    }

    // MR3: Horizontal shift x -> (x - d) shifts all roots by +d
    @Test
    void mr3_horizontalShift() throws Exception {
        double a = 1.0, b = -5.0, c = 6.0, d = 2.0;
        Set<String> expected = new HashSet<>();
        for (String r : solveRoots(a, b, c)) {
            expected.add(String.valueOf(Math.round(Double.parseDouble(r) + d)));
        }
        assertEquals(expected, solveRoots(a, b - 2 * a * d, a * d * d - b * d + c));
    }

    // MR4: Reversed coefficients p = (c, b, a) invert all non-zero roots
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