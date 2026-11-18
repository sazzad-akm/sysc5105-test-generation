# DateHelper: Metamorphic Testing

## Method

Following the lecture (Metamorphic Testing, slides 51–53): a metamorphic relation (MR) is a pair

- **Ri(x, p)**: an input relation we control. From a seed input x we produce a follow-up input p.
- **Ro(y, q)**: an output relation we can check. y is the output for x, q is the output for p.

Procedure:
1. Generate (randomly) seed inputs x1, …, xn.
2. Morph each seed with Ri to get follow-up inputs p1, …, pn.
3. Execute the program on every xi and pi, giving yi and qi.
4. If any Ro(yi, qi) does not hold, there is a failure.

The oracle is the relation between two outputs, not an expected value for one input.

**Unit under test:** the assignment's conversion (same scope as category-partition):

```java
long t = DateHelper.parseDate(date, format);                        // text -> time
String out = DateHelper.getDesiredFormat(DateFormats.S_DDMMYYYY, t); // time -> dd/MM/yyyy
```

Seed input x = a date written as `yyyy-MM-dd`. Output y = the converted `dd/MM/yyyy` string (and, for MR3, the time returned by `parseDate`).

## Metamorphic relations

All MRs come from properties of the calendar and of date formats (`datehelper-spec.md`, G2, G4, G6), not from the code.

| MR | Ri: follow-up p from seed x | Ro: relation between y and q | Why it holds |
|----|-----------------------------|------------------------------|--------------|
| MR1 Format independence | p = the same date as x, written in another input format (`dd-MMM-yyyy`, `dd/MM/yyyy`, `yyyy/MM/dd` or `dd-MM-yyyy`) | q = y | The input format only changes how the date is written, not which date it is (G6). |
| MR2 400-year cycle | p = x with the year increased by 400 | q = y with its year increased by 400 | The Gregorian calendar repeats exactly every 400 years: the leap-year rule (G4) gives the same result for year Y and Y + 400, so the same day and month exist. |
| MR3 Order | p = the next calendar day after x | time(q) > time(y), where time = the value returned by `parseDate` | A later date must be a later point in time. |

For every MR, the follow-up p is a valid date (built with the spec's calendar rules), so it must not be rejected: if `parseDate` returns `0` for p (rejected, G7), that is a failure.

## Seed generation

- **n = 10** random seeds, generated with `java.util.Random` and a fixed random seed (`5105`), so every run uses the same inputs (reproducible).
- Each seed is a **valid** date: year uniform in 1600–2400, month uniform in 1–12, day uniform from 1 to the month's length (using the leap-year rule G4).
- MR1 rotates through the four alternative input formats (seed 1 → `dd-MMM-yyyy`, seed 2 → `dd/MM/yyyy`, …), with English month names (G3).
- The same 10 seeds are morphed by all three MRs.

Total: 10 seeds × 3 MRs = **30 test cases**; each executes the conversion twice (seed and follow-up).

## Rejected executions

- If the program rejects a **seed** (`parseDate` returns `0`), there is no y, so the MR cannot be checked: the test case is **skipped**.
- If the **follow-up** is rejected, that is a **failure** (see above).

## Notes

- The tests fix the locale to `Locale.US` (G3), as in category-partition.
- Seeds are valid dates only. Invalid dates (e.g. 30 February) are covered by category-partition; this is a deliberate difference between the two techniques, to discuss in the comparison.
- Years before 1600 are not used: historical calendar changes (Julian to Gregorian, 1582) are outside the specification.
