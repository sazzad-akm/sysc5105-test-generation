# DateHelper: Reconstructed Specification

## Why this document exists

No specification was provided for `DateHelper`. To test it as a black box, we reconstructed one from its **public interface only**:

- method names, parameters and return types
- the Javadoc comments written by the developer
- the public `DateFormats` enum (names and patterns)
- the assignment text: *"Convert dates between different formats (YYYY-MM-DD to DD/MM/YYYY). Incorrect conversions can result in data inconsistency, booking errors, or financial mismatches."*

Method bodies were **not** used. Where the interface does not say what should happen, the behaviour is recorded as an **assumption (A)** or an **open question (Q)**. This document is the test oracle for all three techniques.

## General assumptions

| # | Assumption | Source |
|---|------------|--------|
| G1 | A `long time` is milliseconds since 1970-01-01 00:00:00 UTC (standard Java convention), interpreted in the machine's default time zone. | Parameter type `long`, Java convention |
| G2 | Pattern letters follow standard Java date patterns: `yyyy` 4-digit year, `yy` 2-digit year, `MM` month number, `MMM` short month name (Jan, Feb, ...), `dd` day, `hh` hour 01–12, `HH` hour 00–23, `mm` minutes, `ss` seconds, `a` AM/PM. | `DateFormats` patterns |
| G3 | Month names and AM/PM are in English. Tests fix the locale to `Locale.US`. | Assumption (the interface does not state a locale) |
| G4 | Only real calendar dates are valid: months 1–12, days 1 to the month's length, 29 Feb only in leap years (divisible by 4, except centuries not divisible by 400). | General knowledge of dates; assignment says incorrect conversions cause errors |
| G5 | An invalid or unparsable input should be **rejected**, never silently turned into a different date. | Assignment text |
| G7 | *How* an invalid input is rejected: no method declares an exception, so the interface does not say. **Decision:** for the `long` parsing methods, rejection means returning **`0`**. (This was open question Q1.) Limitation: `0` is also a real time (1970-01-01 00:00 UTC), so a valid input could in principle give the same value. | Decision taken by the testers |
| G6 | Converting a date between formats must keep the same day, month and year. | Assignment text |

## Methods

### Parsing (text → time)

| Method | Assumed behaviour | Source | Open questions |
|--------|-------------------|--------|----------------|
| `long parseDate(String date, DateFormats f)` | Returns the time (G1) of `date`, which is written in format `f`. | Name, parameters, return type | Invalid input: returns `0` (G7) |
| `long parseAnyDate(String date)` | Tries the `DateFormats` patterns and returns the parsed time if any pattern matches. | Javadoc: *"loop through ... possible formats and returns the parsed date if any match"* | Q2: if several patterns match, which one wins? Q3: if none match, what is returned? |
| `long getDateOnly(String date)` | Parses `date` written as `dd/MM/yyyy` and returns its time. | Javadoc `@return dd/MM/yyyy`, return type `long` | Invalid input: returns `0` (G7) |

### Formatting (time → text)

| Method | Assumed behaviour | Source |
|--------|-------------------|--------|
| `String getDesiredFormat(DateFormats f, long date)` | Returns `date` written in format `f`. | Name, parameters |
| `String getDesiredFormat(DateFormats f)` | Returns the **current** date/time written in format `f`. | Name; no time parameter |
| `String getDateOnly(long time)` | Returns `time` as `dd/MM/yyyy`. | Javadoc `@return dd/MM/yyyy` |
| `String getDateAndTime(long time)` | Returns `time` as `dd/MM/yyyy, hh:mm a`. | Javadoc `@return dd/MM/yyyy, hh:mm a` |
| `String getDateAndTime(String time)` | Returns the given time as `dd/MM/yyyy, hh:mm a`. | Javadoc `@return dd/MM/yyyy, hh:mm a` |
| `String getTimeOnly(long time)` | Returns `time` as `hh:mm a`. | Javadoc `@return hh:mm a` |

- **Q4**: `getDateAndTime(String time)` does not say what the input string should look like (milliseconds as text? a date in some format?).

### Today-based (depend on the current date)

| Method | Assumed behaviour | Source |
|--------|-------------------|--------|
| `String getToday()` | Today's date as `dd/MM/yyyy`. | Javadoc |
| `String getTomorrow()` | Tomorrow's date as `dd/MM/yyyy`. | Javadoc |
| `String getTodayWithTime()` | Current date and time as `dd/MM/yyyy HH:mm:ss`. | Javadoc |
| `String getDateFromDays(int numOfDays)` | The date `numOfDays` days from today (negative = in the past). | Name, parameter |

- **Q5**: `getDateFromDays` has no Javadoc, so its output format is unknown.
- These cannot have fixed expected values; they are tested with relations (e.g. tomorrow = today + 1 day).

### Differences between dates

| Method | Assumed behaviour | Source |
|--------|-------------------|--------|
| `Long getDaysBetweenTwoDate(String old, String newDate, DateFormats f)` | Number of whole days between `old` and `newDate`, both written in format `f`. | Name, Javadoc `@return number of days` |
| `Long getHoursBetweenTwoDate(String old, String newDate, DateFormats f)` | Number of whole hours between them. | Name, Javadoc `@return number of hours` |
| `Long getMinutesBetweenTwoDates(String old, String newDate, DateFormats f)` | Number of whole minutes between them. | Name (no Javadoc) |

- **A1 (direction)**: the parameter names `old` and `newDate` suggest `old` is the earlier date, so we assume the result is **positive when `newDate` is after `old`**.
- **Q6**: the Javadoc says the inputs *"must be dd/MM/yyyy, hh:mm a"*, but the method also takes a format `f`. We assume `f` decides the format, and the Javadoc is out of date.
- **Q7**: the return type is `Long` (an object, not `long`), which suggests `null` may be returned in some case, probably invalid input (compare G7). Not stated.
- **Q8**: is "whole days" rounded down, or calendar days? Assumed: calendar days for date-only formats (e.g. 01/03/2024 − 01/02/2024 = 29 days).

### Formats

`DateFormats` has 44 patterns. Each constant's `getDateFormat()` returns its pattern, e.g. `D_YYYYMMDD → yyyy-MM-dd`, `S_DDMMYYYY → dd/MM/yyyy`. The assignment's conversion is `D_YYYYMMDD → S_DDMMYYYY`.

## Gaps in the specification (for the report)

Q2–Q8 are places where the interface does not define the behaviour. Any test that depends on them relies on our assumption, and a mismatch there may be a spec gap rather than a fault. Q1 (how invalid input is rejected) was also a gap; it was closed by a decision (G7), not by the interface.
