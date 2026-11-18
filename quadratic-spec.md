# Quadratic Equation Solver: Specification

## Sources

The specification is taken from three places. No method bodies were used.

1. **Assignment text** (case study):
   > *"A program that solves quadratic equations of the form ax² + bx + c = 0. The program must correctly handle various scenarios, including real and complex roots, and edge cases where coefficients may be zero."*

2. **Program documentation** (README of the original project, https://github.com/pof-mchliakh/Quadratic-Equation-Solver):
   > *"Real and complex roots are supported, but not complex coefficients. Loss of precision due to round-off error and other conditions is detected where possible and computation is aborted. A mixed approach is used in place of the Quadratic Formula to avoid subtractive cancellation. Newton's Method is used to compute the square root."*

3. **Public interface** (what a user or caller can see):
   - `public static void solveQuadratic(double a, double b, double c) throws NotEnoughPrecisionException`: prints the roots; can throw `NotEnoughPrecisionException`
   - The program's welcome text: *"ax^2 + bx + c = 0, where x is an unknown, a, b, and c are constants, and a is not zero."*

## Requirements

| # | Requirement | Source |
|---|-------------|--------|
| R1 | Inputs a, b, c are real numbers (no complex coefficients). | README |
| R2 | When the discriminant b² − 4ac is positive, the program gives the two distinct real roots. | Assignment, maths |
| R3 | When the discriminant is zero, the program gives the single repeated root −b/(2a). | Assignment, maths |
| R4 | When the discriminant is negative, the program gives the two complex roots p ± qi, with p = −b/(2a) and q = √(4ac − b²)/(2|a|), written in standard form (real part, then "+" or "−", then the imaginary magnitude). | Assignment, README, maths |
| R5 | a = 0 is not a quadratic equation, so the computation is aborted (`NotEnoughPrecisionException`). | Welcome text ("a is not zero"), throws clause |
| R6 | b = 0 or c = 0 are valid inputs and must be solved correctly (e.g. c = 0 gives the roots 0 and −b/a; b = 0 with a, c of the same sign gives ±i·√(c/a)). | Assignment ("coefficients may be zero"), maths |
| R7 | When precision is lost (round-off, overflow and "other conditions"), the computation is aborted with `NotEnoughPrecisionException` instead of printing wrong roots. | README, throws clause |

## How the specification was used

- R2–R4 give the expected roots for the valid frames (computed with the quadratic formula).
- R5 gives the expected result of F1 (a = 0).
- R6 gives the expected result of F2 (c = 0) and F12 (b = 0).
- R7 gives the expected result of F13 (extreme values, overflow).
- The "mixed approach" and "Newton's Method" describe *how* the program computes, not *what* the result should be, so they do not change any expected value.

## Gaps and conflicts (for the report)

- **G-Q1, "where possible" is vague (R7):** the documentation does not say exactly when precision loss must be detected. There is no exact threshold for overflow or round-off, so there is no boundary on-point/off-point for it, and for inputs with a risk of round-off the oracle can only be "correct roots or an abort", not one exact value.
- **G-Q2, c = 0 (R6 vs R7):** the assignment requires zero coefficients to be handled. The documentation allows aborting only when precision is lost. With c = 0 the roots (0 and −b/a) are exact, so no precision is lost and an abort is not allowed by either source. F2 therefore expects the roots.
- **G-Q3, output format:** neither source defines the exact output text (labels `x1 =`, `x2 =`, how many digits, which root is printed first). The format and the root order used in the tests were inferred from the program's output for simple cases (e.g. (1, 2, 1) → `x1 = -1`).
- **G-Q4, a = 0 error type:** the welcome text says a must not be zero but does not say how `solveQuadratic` reports it. The only error the interface declares is `NotEnoughPrecisionException`, so that is the expected result.
