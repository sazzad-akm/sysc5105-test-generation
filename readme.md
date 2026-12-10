# SYSC 5105 Course Project: Automated Test Case Generation

Three black-box test generation techniques applied to two Java programs and compared on coverage, execution time, mutation score and fault detection.

- **Techniques:** category-partition (CP), combinatorial testing (Comb), metamorphic testing (MT)
- **Programs:** `Quadratic` (quadratic equation solver) and `DateHelper` (date conversion)
- **Author:** A K M Sazzad Hossain

## Requirements

- Windows
- JDK 11, with `JAVA_HOME` set to its folder
- Maven 3.9, with its `bin` folder on `PATH`
- Internet access for the first run (Maven downloads JUnit, JaCoCo and PIT)

The scripts set the locale to Canadian English (`en_CA`) and the time zone to America/Toronto, because some `DateHelper` tests depend on them.

## How to run

From the project folder:

```
./run-tests.bat
./run-pit.bat
```

| Script | What it does | Output |
|---|---|---|
| `run-tests.bat` | Runs each technique 5 times | `results/reports-<date-time>/`: test results, execution times, JaCoCo coverage |
| `run-pit.bat` | Runs PIT for each program and technique (6 runs) | `results/pit-<date-time>/`: mutation reports |

**Failing tests are expected.** 20 of the 102 tests fail because they reveal faults in the programs. They are tagged `observed-failure` and excluded only from PIT, which needs passing tests.

### All three techniques together

```
$env:JAVA_TOOL_OPTIONS = "-Duser.language=en -Duser.country=CA -Duser.timezone=America/Toronto"
mvn clean test "-Dmaven.test.failure.ignore=true"
```

Coverage report: `target/site/jacoco/index.html`

### Results before the improvements (S0)

The first version of the tests is in commit `6e41d55`:

```
git worktree add ../before 6e41d55
copy run-tests.bat ../before
copy run-pit.bat ../before
cd ../before
./run-tests.bat
./run-pit.bat
```

## Folders

| Path | Content |
|---|---|
| `src/main/java` | Programs under test |
| `src/test/java` | Six test classes, one per program and technique |
| `results` | Raw data |
| `submission` | Paper and video |

## Raw data (`results`)

| Folder | Version |
|---|---|
| `reports-20261206-190602`, `pit-20261206-190830` | Before the improvements (S0, 84 tests) |
| `reports-20261206-195717`, `pit-20261206-195944` | After the first improvement round (155 tests) |
| `reports-20261207-141437`, `pit-20261207-141544` | **Final (102 tests), used in the paper** |

In each `reports-*` folder:
- `summary.csv`: average, minimum and maximum time per technique, in seconds
- `summary-by-class.csv`: the same per test class
- `times.csv`: every run
- `<Technique>/jacoco/index.html`: coverage report
- `<Technique>/run1` to `run5`: test results of each run

In each `pit-*` folder, every `<Program>-<Technique>` folder has `index.html` (report) and `mutations.csv` (all mutants).

## Final results

| | CP | Comb | MT | All three |
|---|---|---|---|---|
| Tests | 31 | 45 | 26 | 102 |
| Failing tests | 7 | 10 | 3 | 20 |
| Quadratic branches | 18/34 | 20/34 | 22/34 | 23/34 |
| DateHelper lines | 31/69 | 28/69 | 22/69 | 31/69 |
| Quadratic mutation score | 67% | 67% | 67% | not measured |
| DateHelper mutation score | 33% | 33% | 24% | not measured |
| Average time (5 runs) | 0.134 s | 0.137 s | 0.111 s | not measured |

## Sources of the programs

- Quadratic: https://github.com/pof-mchliakh/Quadratic-Equation-Solver
- DateHelper: https://github.com/k0shk0sh/The-Flash