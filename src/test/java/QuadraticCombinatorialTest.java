import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class QuadraticCombinatorialTest {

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

    private String runTest(double a, double b, double c) throws NotEnoughPrecisionException {
        Quadratic.solveQuadratic(a, b, c);
        return captured.toString().replace("\r\n", "\n").trim();
    }

    /*
     * Pairwise Testing Note:
     * coefficients (a, b, c) into {-, 0, +} produces 27 possible 2-way
     * parameter pairs across (ab), (ac), and (bc) [3 pairs * 9 sign combinations].
     * Since each test call passes all 3 parameters together—covering 3 pairs per
     * execution, a minimal covering array of 9 test cases achieves 100% coverage of
     * all
     * 27 pairs (9 test cases * 3 pairs = 27 pairs) instead of all 27 full
     * combinations.
     */

    @Test
    @Tag("observed-failure")
    void TC1_aNeg_bNeg_cNeg() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = -1 + 2i\n" +
                        "x2 = -1 - 2i",
                runTest(-1, -2, -5));
    }

    @Test
    @Tag("observed-failure")
    void TC2_aNeg_bZero_cZero() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 0",
                runTest(-2, 0, 0));
    }

    @Test
    void TC3_aNeg_bPos_cPos() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 4\n" +
                        "x2 = -1",
                runTest(-1, 3, 4));
    }

    @Test
    void TC4_aZero_bNeg_cZero() {
        // a = 0 reduces the equation to -4x = 0 (linear, not quadratic);
        // black-box expectation is an exception rather than quadratic root output.
        assertThrows(Exception.class, () -> runTest(0, -4, 0));
    }

    @Test
    void TC5_aZero_bZero_cPos() {
        // a = 0 and b = 0 leaves 5 = 0 (inconsistent equation with no variable term);
        // black-box expectation is an exception for non-quadratic input.
        assertThrows(Exception.class, () -> runTest(0, 0, 5));
    }

    @Test
    void TC6_aZero_bPos_cNeg() {
        // a = 0 reduces the equation to 2x - 6 = 0 (linear, not quadratic);
        // black-box expectation is an exception rather than quadratic root output.
        assertThrows(Exception.class, () -> runTest(0, 2, -6));
    }

    // Mutants were alive for a:1 b:-5 c:6; then changed to 2 -4 10 (same sign blocks, a != 1, b != 0,
    // complex roots) that kill the mutants. The expected result changes because the roots are now complex.
    @Test
    void TC7_aPos_bNeg_cPos() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 1 + 2i\n" +
                        "x2 = 1 - 2i",
                runTest(2, -4, 10));
    }

    @Test
    void TC8_aPos_bZero_cNeg() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 3\n" +
                        "x2 = -3",
                runTest(1, 0, -9));
    }

    @Test
    @Tag("observed-failure")
    void TC9_aPos_bPos_cZero() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = -3\n" +
                        "x2 = 0",
                runTest(2, 6, 0));
    }

    /*
     * Three-Way (Full Combinatorial) Testing Note:
     * Partitioning coefficients (a, b, c) into {-, 0, +} yields 3^3 = 27 total
     * 3-variable combinations. Because 9 of those combinations (TC1–TC9) were
     * already executed in the pairwise test suite above, they are excluded here;
     * the remaining 18 combinations (TC10–TC27) complete 100% 3-way coverage.
     */

    @Test
    @Tag("observed-failure")
    void TC10_aNeg_bNeg_cZero() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = -4\n" +
                        "x2 = 0",
                runTest(-1, -4, 0));
    }

    @Test
    void TC11_aNeg_bNeg_cPos() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = -4\n" +
                        "x2 = 1",
                runTest(-1, -3, 4));
    }

    @Test
    @Tag("observed-failure")
    void TC12_aNeg_bZero_cNeg() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 2i\n" +
                        "x2 = -2i",
                runTest(-1, 0, -4));
    }

    @Test
    void TC13_aNeg_bZero_cPos() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = -3\n" +
                        "x2 = 3",
                runTest(-1, 0, 9));
    }

    @Test
    @Tag("observed-failure")
    void TC14_aNeg_bPos_cNeg() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 1 + 2i\n" +
                        "x2 = 1 - 2i",
                runTest(-1, 2, -5));
    }

    @Test
    @Tag("observed-failure")
    void TC15_aNeg_bPos_cZero() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 3\n" +
                        "x2 = 0",
                runTest(-2, 6, 0));
    }

    @Test
    void TC16_aZero_bNeg_cNeg() {
        // a = 0 reduces the equation to -2x - 6 = 0 (linear, not quadratic);
        // black-box expectation is an exception rather than quadratic root output.
        assertThrows(Exception.class, () -> runTest(0, -2, -6));
    }

    @Test
    void TC17_aZero_bNeg_cPos() {
        // a = 0 reduces the equation to -2x + 6 = 0 (linear, not quadratic);
        // black-box expectation is an exception rather than quadratic root output.
        assertThrows(Exception.class, () -> runTest(0, -2, 6));
    }

    @Test
    void TC18_aZero_bZero_cNeg() {
        // a = 0 and b = 0 leaves -5 = 0 (inconsistent equation with no variable term);
        // black-box expectation is an exception for non-quadratic input.
        assertThrows(Exception.class, () -> runTest(0, 0, -5));
    }

    @Test
    void TC19_aZero_bZero_cZero() {
        // a = 0, b = 0, and c = 0 leaves 0 = 0 (degenerate identity, not quadratic);
        // black-box expectation is an exception for non-quadratic input.
        assertThrows(Exception.class, () -> runTest(0, 0, 0));
    }

    @Test
    void TC20_aZero_bPos_cZero() {
        // a = 0 reduces the equation to 4x = 0 (linear, not quadratic);
        // black-box expectation is an exception rather than quadratic root output.
        assertThrows(Exception.class, () -> runTest(0, 4, 0));
    }

    @Test
    void TC21_aZero_bPos_cPos() {
        // a = 0 reduces the equation to 2x + 6 = 0 (linear, not quadratic);
        // black-box expectation is an exception rather than quadratic root output.
        assertThrows(Exception.class, () -> runTest(0, 2, 6));
    }

    @Test
    void TC22_aPos_bNeg_cNeg() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 4\n" +
                        "x2 = -1",
                runTest(1, -3, -4));
    }

    @Test
    @Tag("observed-failure")
    void TC23_aPos_bNeg_cZero() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 3\n" +
                        "x2 = 0",
                runTest(2, -6, 0));
    }

    @Test
    @Tag("observed-failure")
    void TC24_aPos_bZero_cZero() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 0",
                runTest(2, 0, 0));
    }

    @Test
    void TC25_aPos_bZero_cPos() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = 2i\n" +
                        "x2 = -2i",
                runTest(1, 0, 4));
    }

    @Test
    void TC26_aPos_bPos_cNeg() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = -4\n" +
                        "x2 = 1",
                runTest(1, 3, -4));
    }

    // Mutants were alive for a:1 b:5 c:6; then changed to 2 8 8 (same sign blocks, a != 1,
    // discriminant = 0) that kill the mutants. The expected result changes to one repeated root.
    @Test
    void TC27_aPos_bPos_cPos() throws NotEnoughPrecisionException {
        assertEquals(
                "x1 = -2",
                runTest(2, 8, 8));
    }

}
