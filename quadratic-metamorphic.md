# Quadratic: Metamorphic Testing

## Method

Following the lecture (Metamorphic Testing, slides 51–53): a metamorphic relation (MR) is a pair

- **Ri(x, p)**: an input relation we control. From a seed input x we produce a follow-up input p.
- **Ro(y, q)**: an output relation we can check. y is the output for x, q is the output for p.

Procedure:
1. Generate (randomly) seed inputs x1, …, xn.
2. Morph each seed with Ri to get follow-up inputs p1, …, pn.
3. Execute the program on every xi and pi, giving yi and qi.
4. If any Ro(yi, qi) does not hold, there is a failure.

No expected value is needed for any single input: the oracle is the relation between two outputs (a property-based oracle, not an expected-value oracle as in category-partition).

**Unit under test:** `Quadratic.solveQuadratic(a, b, c)`. Input x = (a, b, c). Output y = the roots printed by the program.

## Metamorphic relations

All MRs come from algebra on ax² + bx + c = 0 (`quadratic-spec.md`, R2–R4), not from the code.

| MR | Ri: follow-up p from seed x = (a, b, c) | Ro: relation between roots(y) and roots(q) | Why it holds |
|----|------------------------------------------|---------------------------------------------|--------------|
| MR1 Scaling | p = (k·a, k·b, k·c), k ≠ 0 | roots(q) = roots(y) | k(ax² + bx + c) = 0 has the same solutions as ax² + bx + c = 0. |
| MR2 Mirror | p = (a, −b, c) | roots(q) = −roots(y) | If r solves ax² + bx + c = 0, then a(−r)² − b(−r) + c = ar² + br + c = 0, so −r solves the follow-up. |
| MR3 Reciprocal | p = (c, b, a), c ≠ 0 | roots(q) = 1 / roots(y) | If r solves ax² + bx + c = 0 (r ≠ 0 because c ≠ 0), then c(1/r)² + b(1/r) + a = (c + br + ar²)/r² = 0. |
| MR4 Root scaling | p = (a, m·b, m²·c), m ≠ 0 | roots(q) = m · roots(y) | a(mr)² + mb(mr) + m²c = m²(ar² + br + c) = 0, so m·r solves the follow-up. |

The relations hold for real and complex roots alike.

## Seed generation

- **n = 10** random seeds, generated with `java.util.Random` and a fixed random seed (`5105`), so every run uses the same inputs (reproducible).
- a, b, c: uniform in [−10, 10] with one decimal (step 0.1), never 0. (0 is excluded so that every seed is a quadratic with c ≠ 0, as MR3 requires; zero coefficients are covered by category-partition.)
- k (MR1) and m (MR4): random integers in {−5, …, −1, 1, …, 5}.
- The same 10 seeds are morphed by all four MRs (as in the lecture's sin() example).

Total: 10 seeds × 4 MRs = **40 test cases**; each executes the program twice (seed and follow-up).

## How outputs are compared

- **Reading the output:** the printed lines `x1 = …` and `x2 = …` are read back as numbers in the usual notation: a real number (`-1.5`), a complex number (`0.5 + 0.86i`, `0.5 - 0.86i`), or a purely imaginary one (`i`, `-2.0i`). If only `x1` is printed, the root is counted twice (a repeated root).
- **As a set:** the two roots are compared as an unordered pair, because no source specifies which root is printed first (`quadratic-spec.md`, G-Q3).
- **With a tolerance:** two roots z and w are equal if |z − w| ≤ 10⁻⁶ · max(1, |z|), because printed values are rounded floating-point numbers.

## Aborted executions

- If the program aborts on a **seed** (`NotEnoughPrecisionException`), there is no y, so the MR cannot be checked: the test case is **skipped** (reported as skipped by JUnit).
- If the seed has roots but the **follow-up** aborts, that is a **failure**: the follow-up is a valid equation of the same kind, so Ro requires roots.

## Notes

- Random seeds with a ∈ [−10, 10] and c ≠ 0 do not hit zero coefficients or extreme values. Those cases are covered by category-partition (F1, F2, F12, F13); this is a deliberate difference between the two techniques, to discuss in the comparison.
- MRs check the **values** of the roots, not the exact printed text, so they do not check the output format.
