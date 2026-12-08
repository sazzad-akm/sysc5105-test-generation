import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Category-Partition Test Suite for Quadratic.solveQuadratic(double a, double b, double c).
 *
 * 1. Parameters & Environment:
 *    - Parameters: a (double), b (double), c (double)
 *    - Environment: System.out (captured via ByteArrayOutputStream as the output oracle)
 *
 * 2. Characteristics, Blocks & Constraints:
 *    - Coefficient a:
 *        A1: Zero (a == 0)     [error]          -> throws IllegalArgumentException (tested once)
 *        A2: Negative (a < 0)  [property negA]
 *        A3: Positive (a > 0)  [property posA]
 *    - Coefficient b:
 *        B1: Zero (b == 0)     [property zeroB]
 *        B2: Negative (b < 0)
 *        B3: Positive (b > 0)
 *    - Coefficient c:
 *        C1: Zero (c == 0)     [single]         -> degenerate root at x = 0 (tested once)
 *        C2: Negative (c < 0)
 *        C3: Positive (c > 0)
 *    - Discriminant (delta = b^2 - 4ac):
 *        D1: delta > 0 (Two distinct real roots) [if !zeroB or (negA and C3) or (posA and C2)]
 *        D2: delta == 0 (One repeated real root) [single]
 *        D3: delta < 0 (Complex conjugate roots) [if (negA and C2) or (posA and C3)]
 *
 * 3. Pruned Test Frames (9 Feasible Frames vs. 27 Unconstrained Combinations):
 *    - TF1: (A1) [error]          -> (0.0, 4.0, -4.0)  => IllegalArgumentException
 *    - TF2: (A3, B1, C1) [single] -> (1.0, 0.0, 0.0)   => "x1 = 0"
 *    - TF3: (A3, B2, C3, D1)      -> (1.0, -5.0, 6.0)  => "x1 = 3\nx2 = 2"
 *    - TF4: (A3, B3, C2, D1)      -> (1.0, 3.0, -4.0)  => "x1 = 1\nx2 = -4"
 *    - TF5: (A3, B1, C2, D1)      -> (2.0, 0.0, -18.0)  => "x1 = 3\nx2 = -3"
 *    - TF6: (A3, B3, C3, D2) [single] -> (1.0, 4.0, 4.0) => "x1 = -2"
 *    - TF7: (A3, B3, C3, D3)      -> (2.0, 4.0, 10.0)   => "x1 = -1 + 2i\nx2 = -1 - 2i"
 *    - TF8: (A2, B3, C3, D1)      -> (-1.0, 3.0, 4.0)  => "x1 = -1\nx2 = 4"
 *    - TF9: (A2, B2, C2, D3)      -> (-1.0, -2.0, -5.0)=> "x1 = -1 + 2i\nx2 = -1 - 2i"
 */
public class QuadraticCategoryPartitionTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp() {
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private String runSolve(double a, double b, double c) throws Exception {
        Quadratic.solveQuadratic(a, b, c);
        return captured.toString().replace("\r\n", "\n").trim();
    }

    // TF1: [A1: a == 0] [error] -> solveQuadratic throws
    // NotEnoughPrecisionException (a == 0 check is only in main)
    @Test
    void TF1_zeroA_error_throwsNotEnoughPrecisionException() {
        assertThrows(NotEnoughPrecisionException.class, () -> Quadratic.solveQuadratic(0.0, 4.0, -4.0));
    }

    // TF2: [A3: a > 0, B1: b == 0, C1: c == 0] [single] -> Repeated root at 0
    @Test
    @Tag("observed-failure")
    void TF2_zeroBAndC_single_repeatedZeroRoot() throws Exception {
        assertEquals("x1 = 0", runSolve(1.0, 0.0, 0.0));
    }

    // TF3: [A3: a > 0, B2: b < 0, C3: c > 0, D1: delta > 0] -> Two distinct
    // positive real roots
    @Test
    void TF3_posA_negB_posC_twoDistinctRealRoots() throws Exception {
        assertEquals("x1 = 3\nx2 = 2", runSolve(1.0, -5.0, 6.0));
    }

    // TF4: [A3: a > 0, B3: b > 0, C2: c < 0, D1: delta > 0] -> Mixed-sign distinct real roots
    @Test
    void TF4_posA_posB_negC_twoDistinctRealRoots() throws Exception {
        assertEquals("x1 = -4\nx2 = 1", runSolve(1.0, 3.0, -4.0));
    }

    // TF5: [A3: a > 0, B1: b == 0, C2: c < 0, D1: delta > 0] -> Symmetric real roots
    // Mutant was alive for a:1 b:0 c:-9; then changed(scaled) to 2 0 -18 that kill the mutant but doen't change the result.  
    @Test
    void TF5_posA_zeroB_negC_symmetricRealRoots() throws Exception {
        assertEquals("x1 = 3\nx2 = -3", runSolve(2.0, 0.0, -18.0));
    }

    // TF6: [A3: a > 0, B3: b > 0, C3: c > 0, D2: delta == 0] [single] -> Repeated
    // negative root
    @Test
    void TF6_discriminantZero_single_repeatedRealRoot() throws Exception {
        assertEquals("x1 = -2", runSolve(1.0, 4.0, 4.0));
    }

    // TF7: [A3: a > 0, B3: b > 0, C3: c > 0, D3: delta < 0] -> Complex conjugate
    // roots (a > 0) // Mutant was alive for a:1 b:2 c:5; then changed(scaled) to 2 4 10 that kill the mutant but doen't change the result.  
    @Test
    void TF7_posA_complexConjugateRoots() throws Exception {
        assertEquals("x1 = -1 + 2i\nx2 = -1 - 2i", runSolve(2.0, 4.0, 10.0));
    }

    // TF8: [A2: a < 0, B3: b > 0, C3: c > 0, D1: delta > 0] -> Distinct real roots (a < 0)
    @Test
    void TF8_negA_posB_posC_twoDistinctRealRoots() throws Exception {
        assertEquals("x1 = 4\nx2 = -1", runSolve(-1.0, 3.0, 4.0));
    }

    // TF9: [A2: a < 0, B2: b < 0, C2: c < 0, D3: delta < 0] -> Complex roots (a <
    // 0, exposes sign defect)
    @Test
    @Tag("observed-failure")
    void TF9_negA_complexConjugateRoots() throws Exception {
        assertEquals("x1 = -1 + 2i\nx2 = -1 - 2i", runSolve(-1.0, -2.0, -5.0));
    }
}