import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Metamorphic (black-box) tests for Quadratic.solveQuadratic.
 * Metamorphic relations, seed generation and comparison rules are taken from
 * quadratic-metamorphic.md.
 *
 * Procedure (lecture, slide 52):
 *   1. generate random seeds x1..xn
 *   2. morph each seed with Ri to get follow-ups p1..pn
 *   3. execute the program on xi and pi, giving outputs yi and qi
 *   4. if Ro(yi, qi) does not hold, the test fails
 *
 * MR1 Scaling       p = (k*a, k*b, k*c)   roots(q) = roots(y)
 * MR2 Mirror        p = (a, -b, c)        roots(q) = -roots(y)
 * MR3 Reciprocal    p = (c, b, a)         roots(q) = 1 / roots(y)
 * MR4 Root scaling  p = (a, m*b, m*m*c)   roots(q) = m * roots(y)
 *
 * 10 seeds x 4 MRs = 40 test cases.
 */
public class QuadraticMetamorphicTest {

    private static final int N = 10;                 // number of random seeds
    private static final long RANDOM_SEED = 5105;    // fixed, so runs are reproducible
    private static final double TOLERANCE = 1e-6;    // relative tolerance for comparing roots

    // ------------------------------------------------------------------
    // Seed generation (step 1)
    // ------------------------------------------------------------------

    /** Seeds: (index, a, b, c, k, m). a, b, c in [-10, 10], step 0.1, never 0; k, m in {-5..-1, 1..5}. */
    static Stream<Arguments> seeds() {
        Random random = new Random(RANDOM_SEED);
        List<Arguments> seeds = new ArrayList<>();
        for (int i = 1; i <= N; i++) {
            double a = randomCoefficient(random);
            double b = randomCoefficient(random);
            double c = randomCoefficient(random);
            int k = randomFactor(random);
            int m = randomFactor(random);
            seeds.add(Arguments.of(i, a, b, c, k, m));
        }
        return seeds.stream();
    }

    private static double randomCoefficient(Random random) {
        int tenths;
        do {
            tenths = random.nextInt(201) - 100;   // -100..100
        } while (tenths == 0);
        return tenths / 10.0;
    }

    private static int randomFactor(Random random) {
        int value = random.nextInt(10) - 5;       // -5..4
        return (value >= 0) ? value + 1 : value;  // -5..-1, 1..5
    }

    // ------------------------------------------------------------------
    // Metamorphic relations (steps 2-4)
    // ------------------------------------------------------------------

    // MR1 Scaling: k(ax^2 + bx + c) = 0 has the same roots
    @ParameterizedTest(name = "seed {0}: (a, b, c) = ({1}, {2}, {3}), k = {4}")
    @MethodSource("seeds")
    void mr1_scaling(int i, double a, double b, double c, int k, int m) throws Exception {
        List<double[]> y = seedRoots(a, b, c);
        List<double[]> q = roots(k * a, k * b, k * c);
        assertRelation("MR1", y, q, y);
    }

    // MR2 Mirror: ax^2 - bx + c = 0 has the negated roots
    @ParameterizedTest(name = "seed {0}: (a, b, c) = ({1}, {2}, {3})")
    @MethodSource("seeds")
    void mr2_mirror(int i, double a, double b, double c, int k, int m) throws Exception {
        List<double[]> y = seedRoots(a, b, c);
        List<double[]> q = roots(a, -b, c);
        List<double[]> expected = new ArrayList<>();
        for (double[] r : y) expected.add(new double[] {-r[0], -r[1]});
        assertRelation("MR2", y, q, expected);
    }

    // MR3 Reciprocal: cx^2 + bx + a = 0 has the reciprocal roots (c != 0)
    @ParameterizedTest(name = "seed {0}: (a, b, c) = ({1}, {2}, {3})")
    @MethodSource("seeds")
    void mr3_reciprocal(int i, double a, double b, double c, int k, int m) throws Exception {
        List<double[]> y = seedRoots(a, b, c);
        List<double[]> q = roots(c, b, a);
        List<double[]> expected = new ArrayList<>();
        for (double[] r : y) {
            double d = r[0] * r[0] + r[1] * r[1];
            expected.add(new double[] {r[0] / d, -r[1] / d});   // 1 / (re + im i)
        }
        assertRelation("MR3", y, q, expected);
    }

    // MR4 Root scaling: ax^2 + (m b)x + m^2 c = 0 has the roots multiplied by m
    @ParameterizedTest(name = "seed {0}: (a, b, c) = ({1}, {2}, {3}), m = {5}")
    @MethodSource("seeds")
    void mr4_rootScaling(int i, double a, double b, double c, int k, int m) throws Exception {
        List<double[]> y = seedRoots(a, b, c);
        List<double[]> q = roots(a, m * b, m * m * c);
        List<double[]> expected = new ArrayList<>();
        for (double[] r : y) expected.add(new double[] {m * r[0], m * r[1]});
        assertRelation("MR4", y, q, expected);
    }

    // ------------------------------------------------------------------
    // Running the program and reading its output
    // ------------------------------------------------------------------

    /** Runs the program on a seed; if it aborts, the MR is not applicable and the test is skipped. */
    private static List<double[]> seedRoots(double a, double b, double c) {
        try {
            return roots(a, b, c);
        } catch (NotEnoughPrecisionException e) {
            assumeTrue(false, "seed aborted (NotEnoughPrecisionException): MR not applicable");
            return null;
        }
    }

    /** Runs the program and returns its two roots as {real, imaginary} pairs. */
    private static List<double[]> roots(double a, double b, double c) throws NotEnoughPrecisionException {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true));
        try {
            Quadratic.solveQuadratic(a, b, c);
        } finally {
            System.setOut(original);
        }
        return parseRoots(captured.toString());
    }

    /** Reads "x1 = ..." and "x2 = ..." lines; a single printed root is a repeated root. */
    private static List<double[]> parseRoots(String output) {
        List<double[]> roots = new ArrayList<>();
        for (String line : output.replace("\r\n", "\n").trim().split("\n")) {
            int eq = line.indexOf('=');
            if (eq >= 0) roots.add(parseNumber(line.substring(eq + 1).trim()));
        }
        if (roots.size() == 1) roots.add(roots.get(0));
        return roots;
    }

    /** Parses a real or complex number written as "r", "r + si", "r - si", "si" or "i". */
    private static double[] parseNumber(String text) {
        int plus = text.lastIndexOf(" + ");
        int minus = text.lastIndexOf(" - ");
        int split = Math.max(plus, minus);
        if (split >= 0) {
            double real = Double.parseDouble(text.substring(0, split).trim());
            double imag = parseImaginary(text.substring(split + 3).trim());
            return new double[] {real, (split == minus) ? -imag : imag};
        }
        if (text.endsWith("i")) return new double[] {0, parseImaginary(text)};
        return new double[] {Double.parseDouble(text), 0};
    }

    /** Parses the imaginary part "si", "i", "-i" (each leading '-' flips the sign). */
    private static double parseImaginary(String text) {
        String core = text.substring(0, text.length() - 1);   // drop the 'i'
        double sign = 1;
        while (core.startsWith("-")) {
            sign = -sign;
            core = core.substring(1);
        }
        return sign * (core.isEmpty() ? 1 : Double.parseDouble(core));
    }

    // ------------------------------------------------------------------
    // Checking Ro
    // ------------------------------------------------------------------

    /** Ro holds if the follow-up roots q equal the expected roots (as an unordered pair, with tolerance). */
    private static void assertRelation(String mr, List<double[]> y, List<double[]> q, List<double[]> expected) {
        boolean holds = (close(expected.get(0), q.get(0)) && close(expected.get(1), q.get(1)))
                     || (close(expected.get(0), q.get(1)) && close(expected.get(1), q.get(0)));
        assertTrue(holds, mr + " violated: seed roots " + show(y)
                + ", expected follow-up roots " + show(expected) + ", actual follow-up roots " + show(q));
    }

    private static boolean close(double[] z, double[] w) {
        double diff = Math.hypot(z[0] - w[0], z[1] - w[1]);
        return diff <= TOLERANCE * Math.max(1, Math.hypot(z[0], z[1]));
    }

    private static String show(List<double[]> roots) {
        StringBuilder s = new StringBuilder("[");
        for (double[] r : roots) {
            if (s.length() > 1) s.append(", ");
            s.append(r[0]);
            if (r[1] != 0) s.append(r[1] >= 0 ? " + " : " - ").append(Math.abs(r[1])).append("i");
        }
        return s.append("]").toString();
    }
}
