# DateHelper: Category-Partition Test Frames

## Scope

The function under test is the assignment's conversion, **YYYY-MM-DD → DD/MM/YYYY**:

```java
long t = DateHelper.parseDate(date, DateFormats.D_YYYYMMDD);    // "yyyy-MM-dd"
String result = DateHelper.getDesiredFormat(DateFormats.S_DDMMYYYY, t);   // "dd/MM/yyyy"
```

The input is one string, `date`. Expected results come from `datehelper-spec.md` (the reconstructed specification), mainly:

- **G4**: only real calendar dates are valid (months 1–12, days 1 to the month's length, 29 Feb only in leap years).
- **G5**: an invalid or unparsable input must be **rejected**, never turned into a different date.
- **G7**: rejection means `parseDate` returns `0`.
- **G6**: a conversion must keep the same day, month and year.

## Characteristics and blocks

| Characteristic | Block 1 | Block 2 | Block 3 | Block 4 | Block 5 |
|----------------|---------|---------|---------|---------|---------|
| **A**. What kind of year? | A1: Leap, not a century (2024) | A2: Non-leap (2023) | A3: Century, non-leap (1900) | A4: Century, leap (2000) | — |
| **B**. What kind of month? | B1: 31-day month | B2: 30-day month | B3: February | B4: Outside 1–12 [Error] | — |
| **C**. Where is the day in the month? | C1: First day (01) | C2: Middle (15) | C3: Last valid day | C4: Past the last day [Error] | C5: Zero (00) [Error] |
| **D**. Is the input string well formed? | D1: Yes, `yyyy-MM-dd` | D2: Wrong separator [Error] | D3: Missing part [Error] | D4: Not numeric [Error] | D5: Empty [Error] |

## Constraints

- **[Error] blocks** (B4, C4, C5, D2, D3, D4, D5): each gets a single frame and is not combined with other blocks. Its expected result is **rejected** (G5), meaning `parseDate` returns `0` (G7).
- **Year type matters only for February**: the length of every other month is the same in all years. So B1 and B2 frames use only A2 (2023). February is combined with all four year types only for C3 (last valid day), where the year decides whether the last day is 28 or 29. February with C1 and C2 uses only A2.
- **The last valid day (C3)** depends on B and A: 31 for B1, 30 for B2, and for February 29 in A1/A4 and 28 in A2/A3.
- All valid frames use D1 (well-formed input).

Raw combinations: 4 × 4 × 5 × 5 = 400. After the constraints:
7 error frames (B4, C4, C5, D2, D3, D4, D5) + 6 non-February frames (B1/B2, each with C1, C2, C3) + 2 February frames with C1, C2 + 4 February last-day frames (A1–A4) = **19 frames**.

## Boundaries

| # | Characteristic | Boundary (condition) | On-point | Off-point |
|---|----------------|----------------------|----------|-----------|
| 1 | C: day | day ≥ 1 (C5 / C1) | 2023-01-01 | 2023-01-00 |
| 2 | C: day, 31-day month | day ≤ 31 (C3 / C4) | 2023-12-31 | 2023-12-32 |
| 3 | C: day, 30-day month | day ≤ 30 (C3 / C4) | 2023-04-30 | 2023-04-31 |
| 4 | C: day, Feb, leap (A1) | day ≤ 29 (C3 / C4) | 2024-02-29 | 2024-02-30 |
| 5 | C: day, Feb, non-leap (A2) | day ≤ 28 (C3 / C4) | 2023-02-28 | 2023-02-29 |
| 6 | C: day, Feb, century non-leap (A3) | day ≤ 28 (C3 / C4) | 1900-02-28 | 1900-02-29 |
| 7 | C: day, Feb, century leap (A4) | day ≤ 29 (C3 / C4) | 2000-02-29 | 2000-02-30 |
| 8 | B: month | month ≥ 1 (B4 / B1) | 2023-01-15 | 2023-00-15 |
| 9 | B: month | month ≤ 12 (B1 / B4) | 2023-12-31 | 2023-13-01 |

- All on-points are the same inputs as frames (F1, F2, F3, F6, F9, F10, F11, F12), so they are not repeated.
- Off-points of boundaries 1, 3 and 9 are the same inputs as error frames F15, F14 and F13.
- The other six off-points (boundaries 2, 4, 5, 6, 7, 8) are new tests. Expected result for all off-points: **rejected** (G4, G5), meaning `parseDate` returns `0` (G7).

## Test frames and test cases

| Frame | Blocks | Input `date` | Expected | Why selected |
|-------|--------|--------------|----------|--------------|
| F1 | A2, B1, C1, D1 | `2023-01-01` | `01/01/2023` | First day (C1) of a 31-day month (B1). Also the first day of the year, and the on-point of boundary 1. |
| F2 | A2, B1, C2, D1 | `2023-01-15` | `15/01/2023` | Middle day (C2) of a 31-day month (B1). On-point of boundary 8. |
| F3 | A2, B1, C3, D1 | `2023-12-31` | `31/12/2023` | Last day (C3) of a 31-day month (B1). Also the last day of the year, and the on-point of boundaries 2 and 9. |
| F4 | A2, B2, C1, D1 | `2023-04-01` | `01/04/2023` | First day (C1) of a 30-day month (B2). |
| F5 | A2, B2, C2, D1 | `2023-04-15` | `15/04/2023` | Middle day (C2) of a 30-day month (B2). |
| F6 | A2, B2, C3, D1 | `2023-04-30` | `30/04/2023` | Last day (C3) of a 30-day month (B2). On-point of boundary 3. |
| F7 | A2, B3, C1, D1 | `2023-02-01` | `01/02/2023` | First day (C1) of February (B3). |
| F8 | A2, B3, C2, D1 | `2023-02-15` | `15/02/2023` | Middle day (C2) of February (B3). |
| F9 | A1, B3, C3, D1 | `2024-02-29` | `29/02/2024` | Last day of February in a leap year (A1) is the 29th. On-point of boundary 4. |
| F10 | A2, B3, C3, D1 | `2023-02-28` | `28/02/2023` | Last day of February in a non-leap year (A2) is the 28th. On-point of boundary 5. |
| F11 | A3, B3, C3, D1 | `1900-02-28` | `28/02/1900` | 1900 is divisible by 4 but is a century not divisible by 400, so it is not a leap year (A3). Last day is the 28th. On-point of boundary 6. |
| F12 | A4, B3, C3, D1 | `2000-02-29` | `29/02/2000` | 2000 is a century divisible by 400, so it is a leap year (A4). Last day is the 29th. On-point of boundary 7. |
| F13 | B4 [Error] | `2023-13-01` | Rejected: `parseDate` returns `0` | Month 13 does not exist (B4). Off-point of boundary 9. |
| F14 | C4 [Error] | `2023-04-31` | Rejected: `parseDate` returns `0` | April has 30 days, so the 31st is past the last day (C4). Off-point of boundary 3. |
| F15 | C5 [Error] | `2023-01-00` | Rejected: `parseDate` returns `0` | Day 00 does not exist (C5). Off-point of boundary 1. |
| F16 | D2 [Error] | `2023/01/15` | Rejected: `parseDate` returns `0` | Uses `/` instead of `-`, so it is not in `yyyy-MM-dd` (D2). |
| F17 | D3 [Error] | `2023-01` | Rejected: `parseDate` returns `0` | The day is missing (D3). |
| F18 | D4 [Error] | `hello` | Rejected: `parseDate` returns `0` | Not a date at all (D4). |
| F19 | D5 [Error] | `` (empty) | Rejected: `parseDate` returns `0` | Empty input (D5). |

### Boundary off-point test cases (new inputs only)

| Boundary | Input `date` | Expected | Why selected |
|----------|--------------|----------|--------------|
| 2 | `2023-12-32` | Rejected: `parseDate` returns `0` | One day past the end of a 31-day month. |
| 4 | `2024-02-30` | Rejected: `parseDate` returns `0` | One day past the end of February in a leap year. |
| 5 | `2023-02-29` | Rejected: `parseDate` returns `0` | 29 February in a non-leap year. |
| 6 | `1900-02-29` | Rejected: `parseDate` returns `0` | 29 February in a century non-leap year (1900 is divisible by 4 but not by 400). |
| 7 | `2000-02-30` | Rejected: `parseDate` returns `0` | One day past the end of February in a century leap year. |
| 8 | `2023-00-15` | Rejected: `parseDate` returns `0` | Month 00 does not exist. |

Total: 19 frame tests + 6 boundary off-point tests = **25 tests**.

## Notes

- Expected results come from the specification (`datehelper-spec.md`), not from the program's output.
- The example values are one choice per frame; any date in the same blocks gives the same frame.
- **"Rejected"** means `parseDate` returns **`0`** (decision G7 in `datehelper-spec.md`). For these inputs the test checks the value returned by `parseDate`; for valid inputs it checks the converted `dd/MM/yyyy` string. The interface itself does not define how rejection works, which is a gap to discuss in the report.
- The input format `yyyy-MM-dd` and output format `dd/MM/yyyy` contain only numbers, so the result should not depend on the locale or time zone (G6). The tests still fix the locale to `Locale.US` (G3).
