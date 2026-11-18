import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Category-partition (black-box) tests for Quadratic.solveQuadratic.
 * Test frames and boundaries are taken from quadratic-category-partition.md;
 * expected results come from quadratic-spec.md.
 *
 * Characteristics:
 *   A = sign of a             (A1 neg / A2 zero [Error] / A3 pos)
 *   B = sign of c             (B1 neg / B2 zero [Single] / B3 pos)
 *   C = sign of discriminant  (C1 neg / C2 zero / C3 pos)
 *   D = sign of b             (D1 neg [Single] / D2 zero [Single] / D3 pos)
 *   E = magnitude             (E1 normal / E2 extreme, overflow [Error])
 *
 * 13 frame tests + 6 boundary off-point tests = 19 tests.
 * Boundary on-points are not repeated: they are the same inputs as F1, F2 and F4.
 */
public class QuadraticCategoryPartitionTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void redirectStdout() {
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true));
    }

    @AfterEach
    void restoreStdout() {
        System.setOut(originalOut);
    }

    /**
     * Runs solveQuadratic and returns what it printed, with line endings
     * normalised to "\n" and the trailing newline removed.
     */
    private String runTest(double a, double b, double c) throws NotEnoughPrecisionException {
        Quadratic.solveQuadratic(a, b, c);
        return captured.toString().replace("\r\n", "\n").trim();
    }

    // ------------------------------------------------------------------
    // Test frames
    // ------------------------------------------------------------------

    // F1: A2 [Error] -- a = 0, the equation is not quadratic
    // (also the on-point of boundaries 1 and 2)
    @Test
    void f1_aZero_throws() {
        assertThrows(NotEnoughPrecisionException.class, () -> runTest(0, 2, 3));
        assertEquals("", captured.toString(), "nothing should be printed on error");
    }

    // F2: B2 [Single] (A3, C3, D3) -- c = 0, the equation becomes x^2 + 5x = x(x + 5) = 0,
    // so the roots are -5 and 0. The spec requires the program to handle zero
    // coefficients, so the expected result is these two real roots.
    // (also the on-point of boundaries 3 and 4)
    @Test
    void f2_cZero_rootsMinusFiveAndZero() throws Exception {
        assertEquals(
                "x1 = -5\n" +
                "x2 = 0",
                runTest(1, 5, 0));
    }

    // F3: A3, B3, C1, D3 -- complex roots
    @Test
    void f3_aPos_cPos_discNeg() throws Exception {
        assertEquals(
                "x1 = -0.5 + 0.8660254037844386i\n" +
                "x2 = -0.5 - 0.8660254037844386i",
                runTest(1, 1, 1));
    }

    // F4: A3, B3, C2, D3 -- one repeated root
    // (also the on-point of boundaries 5 and 6)
    @Test
    void f4_aPos_cPos_discZero() throws Exception {
        assertEquals("x1 = -1", runTest(1, 2, 1));
    }

    // F5: A3, B3, C3, D3 -- two real roots
    @Test
    void f5_aPos_cPos_discPos() throws Exception {
        assertEquals(
                "x1 = -4.7912878474779195\n" +
                "x2 = -0.20871215252208003",
                runTest(1, 5, 1));
    }

    // F6: A1, B1, C1, D3 -- complex roots
    // -x^2 + x - 1 = 0 has the complex roots 0.5 +/- 0.866...i, written in
    // standard form (real part, then "+" or "-", then the imaginary magnitude).
    @Test
    void f6_aNeg_cNeg_discNeg() throws Exception {
        assertEquals(
                "x1 = 0.5 + 0.8660254037844386i\n" +
                "x2 = 0.5 - 0.8660254037844386i",
                runTest(-1, 1, -1));
    }

    // F7: A1, B1, C2, D3 -- one repeated root
    @Test
    void f7_aNeg_cNeg_discZero() throws Exception {
        assertEquals("x1 = 1", runTest(-1, 2, -1));
    }

    // F8: A1, B1, C3, D3 -- two real roots
    @Test
    void f8_aNeg_cNeg_discPos() throws Exception {
        assertEquals(
                "x1 = 4.7912878474779195\n" +
                "x2 = 0.20871215252208003",
                runTest(-1, 5, -1));
    }

    // F9: A1, B3, C3, D3 -- a and c have different signs, so disc is always positive
    @Test
    void f9_aNeg_cPos_discPos() throws Exception {
        assertEquals(
                "x1 = 1.618033988749895\n" +
                "x2 = -0.6180339887498948",
                runTest(-1, 1, 1));
    }

    // F10: A3, B1, C3, D3 -- a and c have different signs, so disc is always positive
    @Test
    void f10_aPos_cNeg_discPos() throws Exception {
        assertEquals(
                "x1 = -1.618033988749895\n" +
                "x2 = 0.6180339887498948",
                runTest(1, 1, -1));
    }

    // F11: D1 [Single] (A3, B3, C3) -- b negative, roots are F5's with signs flipped
    @Test
    void f11_bNeg() throws Exception {
        assertEquals(
                "x1 = 4.7912878474779195\n" +
                "x2 = 0.20871215252208003",
                runTest(1, -5, 1));
    }

    // F12: D2 [Single] (A3, B3, C1) -- b zero, x^2 + 1 = 0 gives purely imaginary roots
    @Test
    void f12_bZero() throws Exception {
        assertEquals(
                "x1 = i\n" +
                "x2 = -i",
                runTest(1, 0, 1));
    }

    // F13: E2 [Error] -- coefficients so large that b^2 - 4ac overflows.
    // The documentation says precision loss is detected and the computation is
    // aborted (quadratic-spec.md, R7).
    @Test
    void f13_extremeMagnitude_throws() {
        assertThrows(NotEnoughPrecisionException.class, () -> runTest(1e200, 1e200, 1e200));
        assertEquals("", captured.toString(), "nothing should be printed on error");
    }

    // ------------------------------------------------------------------
    // Boundary off-points (on-points are covered by F1, F2 and F4)
    // ------------------------------------------------------------------

    // Boundary 1: a < 0 (A1 / A2), off-point a just below 0
    @Test
    void boundary1_aJustBelowZero() throws Exception {
        assertEquals(
                "x1 = 20001.49988751687\n" +
                "x2 = -1.4998875168718366",
                runTest(-0.0001, 2, 3));
    }

    // Boundary 2: a > 0 (A2 / A3), off-point a just above 0
    @Test
    void boundary2_aJustAboveZero() throws Exception {
        assertEquals(
                "x1 = -19998.49988748312\n" +
                "x2 = -1.5001125168781646",
                runTest(0.0001, 2, 3));
    }

    // Boundary 3: c < 0 (B1 / B2), off-point c just below 0
    @Test
    void boundary3_cJustBelowZero() throws Exception {
        assertEquals(
                "x1 = -5.000019999920001\n" +
                "x2 = 1.9999920000639994E-5",
                runTest(1, 5, -0.0001));
    }

    // Boundary 4: c > 0 (B2 / B3), off-point c just above 0
    @Test
    void boundary4_cJustAboveZero() throws Exception {
        assertEquals(
                "x1 = -4.999979999919999\n" +
                "x2 = -2.000008000064001E-5",
                runTest(1, 5, 0.0001));
    }

    // Boundary 5: disc < 0 (C1 / C2), off-point disc just below 0 -> complex roots
    @Test
    void boundary5_discJustBelowZero() throws Exception {
        assertEquals(
                "x1 = -1 + 0.00999999999999945i\n" +
                "x2 = -1 - 0.00999999999999945i",
                runTest(1, 2, 1.0001));
    }

    // Boundary 6: disc > 0 (C2 / C3), off-point disc just above 0 -> two close real roots
    @Test
    void boundary6_discJustAboveZero() throws Exception {
        assertEquals(
                "x1 = -1.0099999999999993\n" +
                "x2 = -0.9900000000000007",
                runTest(1, 2, 0.9999));
    }
}
