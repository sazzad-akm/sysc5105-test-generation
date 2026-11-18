# Quadratic: Category-Partition Test Frames

## Characteristics and blocks

| Characteristic | Block 1 | Block 2 | Block 3 |
|----------------|---------|---------|---------|
| **A**. What is the sign of `a`? | A1: Negative | A2: Zero [Error] | A3: Positive |
| **B**. What is the sign of `c`? | B1: Negative | B2: Zero [Single] | B3: Positive |
| **D**. What is the sign of `b`? | D1: Negative [Single] | D2: Zero [Single] | D3: Positive |
| **C**. What is the sign of the discriminant (b² − 4ac)? | C1: Negative | C2: Zero | C3: Positive |
| **E**. What is the magnitude of the coefficients? | E1: Normal | E2: Extreme, overflow [Error] | — |

## Constraints

- **A2** (a = 0): the equation is not quadratic, so the program throws `NotEnoughPrecisionException`. This is an **[Error]** block, so it gets a single frame and is not combined with other blocks.
- **B2** (c = 0): the equation becomes x(ax + b) = 0, which is still solvable, with the roots 0 and −b/a. The spec requires zero coefficients to be handled, so this is a valid input, not an error. It is a **[Single]** block: it is tested once, in a single frame (with A3 and D3; since 4ac = 0, the discriminant is b² > 0, so C3).
- When `a` and `c` have different signs (A1/B3 or A3/B1), −4ac is positive, so the discriminant is always positive (C3 only).
- **D1** (b < 0) and **D2** (b = 0) are **[Single]** blocks: each is tested once, in a single frame, and not combined with the other blocks. All other frames use D3 (b > 0).
- **E2** (extreme magnitude): the coefficients are so large that b² − 4ac cannot be represented (overflow). The documentation (`quadratic-spec.md`, R7) says loss of precision is detected and the computation is aborted, so the expected result is `NotEnoughPrecisionException`. This is an **[Error]** block with a single frame. All other frames use E1 (normal magnitude).
- `b` is one of the three inputs, so it is partitioned by sign like `a` and `c`. `b = 0` also gives a distinct kind of answer: the equation becomes ax² + c = 0, and when a and c have the same sign the roots are purely imaginary (±i·√(c/a)).

Raw combinations: 3 × 3 × 3 × 3 × 2 = 162. After the constraints:
2 error frames (A2, E2) + 3 single frames (B2, D1, D2) + 6 same-sign frames (A1/B1 or A3/B3, each with C1, C2, C3) + 2 different-sign frames (C3 only) = **13 frames**.

## Boundaries

| # | Characteristic | Boundary (condition) | On-point | Off-point |
|---|----------------|----------------------|----------|-----------|
| 1 | A: sign of a | `a < 0` (A1 / A2) | (0, 2, 3) | (-0.0001, 2, 3) |
| 2 | A: sign of a | `a > 0` (A2 / A3) | (0, 2, 3) | (0.0001, 2, 3) |
| 3 | B: sign of c | `c < 0` (B1 / B2) | (1, 5, 0) | (1, 5, -0.0001) |
| 4 | B: sign of c | `c > 0` (B2 / B3) | (1, 5, 0) | (1, 5, 0.0001) |
| 5 | C: sign of disc | `disc < 0` (C1 / C2) | (1, 2, 1), disc = 0 | (1, 2, 1.0001), disc < 0 |
| 6 | C: sign of disc | `disc > 0` (C2 / C3) | (1, 2, 1), disc = 0 | (1, 2, 0.9999), disc > 0 |

Observed results for the boundary inputs (from running `Quadratic.solveQuadratic` once in a scratch environment; re-check on your machine):

| Input (a, b, c) | Result |
|-----------------|--------|
| (0, 2, 3) | `NotEnoughPrecisionException` |
| (-0.0001, 2, 3) | `x1 = 20001.49988751687`, `x2 = -1.4998875168718366` |
| (0.0001, 2, 3) | `x1 = -19998.49988748312`, `x2 = -1.5001125168781646` |
| (1, 5, 0) | `NotEnoughPrecisionException` |
| (1, 5, -0.0001) | `x1 = -5.000019999920001`, `x2 = 1.9999920000639994E-5` |
| (1, 5, 0.0001) | `x1 = -4.999979999919999`, `x2 = -2.000008000064001E-5` |
| (1, 2, 1) | `x1 = -1` |
| (1, 2, 1.0001) | complex: `x1 = -1 + 0.00999999999999945i`, `x2 = -1 - 0.00999999999999945i` |
| (1, 2, 0.9999) | `x1 = -1.0099999999999993`, `x2 = -0.9900000000000007` |

## Test frames and test cases

| Frame | Blocks | (a, b, c) | Expected | Why selected |
|-------|--------|-----------|----------|--------------|
| F1 | A2 [Error] | (0, 2, 3) | `NotEnoughPrecisionException` | a = 0 (A2) means the equation is not quadratic. A2 is an [Error] block, so it is not combined with the other blocks. |
| F2 | B2 [Single] (A3, C3, D3) | (1, 5, 0) | `x1 = -5`, `x2 = 0` | c is zero (B2). B2 is a [Single] block, so it is tested once. The equation becomes x² + 5x = x(x + 5) = 0, so the roots are −5 and 0. |
| F3 | A3, B3, C1, D3 | (1, 1, 1) | `x1 = -0.5 + 0.8660254037844386i`, `x2 = -0.5 - 0.8660254037844386i` | a is positive (A3), c is positive (B3), and the discriminant is negative (C1), so the roots are complex. |
| F4 | A3, B3, C2, D3 | (1, 2, 1) | `x1 = -1` | a is positive (A3), c is positive (B3), and the discriminant is zero (C2), so there is one repeated root. |
| F5 | A3, B3, C3, D3 | (1, 5, 1) | `x1 = -4.7912878474779195`, `x2 = -0.20871215252208003` | a is positive (A3), c is positive (B3), and the discriminant is positive (C3), so there are two real roots. |
| F6 | A1, B1, C1, D3 | (-1, 1, -1) | `x1 = 0.5 + 0.8660254037844386i`, `x2 = 0.5 - 0.8660254037844386i` | a is negative (A1), c is negative (B1), and the discriminant is negative (C1), so the roots are complex. This covers negative a and negative c. |
| F7 | A1, B1, C2, D3 | (-1, 2, -1) | `x1 = 1` | a is negative (A1), c is negative (B1), and the discriminant is zero (C2), so there is one repeated root. |
| F8 | A1, B1, C3, D3 | (-1, 5, -1) | `x1 = 4.7912878474779195`, `x2 = 0.20871215252208003` | a is negative (A1), c is negative (B1), and the discriminant is positive (C3), so there are two real roots. |
| F9 | A1, B3, C3, D3 | (-1, 1, 1) | `x1 = 1.618033988749895`, `x2 = -0.6180339887498948` | a is negative (A1) and c is positive (B3), so their signs differ. Then −4ac is positive, so the discriminant is always positive (C3). |
| F10 | A3, B1, C3, D3 | (1, 1, -1) | `x1 = -1.618033988749895`, `x2 = 0.6180339887498948` | a is positive (A3) and c is negative (B1), so their signs differ. Then −4ac is positive, so the discriminant is always positive (C3). |
| F11 | D1 [Single] (A3, B3, C3) | (1, -5, 1) | `x1 = 4.7912878474779195`, `x2 = 0.20871215252208003` | b is negative (D1). D1 is a [Single] block, so it is tested once. The roots are the mirror image of F5, since changing the sign of b flips the sign of both roots. |
| F12 | D2 [Single] (A3, B3, C1) | (1, 0, 1) | `x1 = i`, `x2 = -i` | b is zero (D2). D2 is a [Single] block, so it is tested once. The equation becomes x² + 1 = 0, so the roots are purely imaginary (±i). |
| F13 | E2 [Error] | (1e200, 1e200, 1e200) | `NotEnoughPrecisionException` | The coefficients are extremely large (E2), so b² − 4ac overflows. The documentation says precision loss is detected and the computation is aborted. E2 is an [Error] block, so it gets a single frame. |

## Notes

- The example values are one choice per frame; any value in the same blocks gives the same frame.
- E (magnitude) has no boundary in the table: the documentation does not say at what size overflow or precision loss must be detected ("where possible"), so there is no known on-point/off-point (gap G-Q1 in `quadratic-spec.md`).
- Total: 13 frame tests + 6 boundary off-point tests = **19 tests**.
- Expected results come from the specification (the mathematically correct roots in standard form), not from the program's output.
