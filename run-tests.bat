@echo off
rem ===========================================================================
rem run-all-reports.bat
rem Runs each technique on its own, 5 times:
rem   3 techniques (CategoryPartition, Combinatorial, Metamorphic) x 5 runs = 15 runs
rem Each run: mvn clean test with only that technique's 2 test classes
rem   (Quadratic + DateHelper), failures allowed so all faults are reported.
rem Saves to results\reports-<stamp>\<Technique>\
rem   jacoco\      JaCoCo report from run 1 (coverage is the same in every run)
rem   run1..run5\  Surefire reports of each run (pass/fail + times)
rem At the end writes:
rem   times.csv             every class time of every run
rem   summary.csv           per technique: average / min / max total time, time per test
rem   summary-by-class.csv  per test class: average / min / max time
rem ===========================================================================
cd /d "%~dp0"

if not defined JAVA_HOME (echo Please set JAVA_HOME to a JDK 11 folder & pause & exit /b 1)
set "PATH=%JAVA_HOME%\bin;%PATH%"
where mvn >nul 2>nul || (echo Please add the Maven bin folder to PATH & pause & exit /b 1)
set "JAVA_TOOL_OPTIONS=-Duser.language=en -Duser.country=CA -Duser.timezone=America/Toronto"

set "RUNS=5"

for /f %%I in ('powershell -NoProfile -Command "Get-Date -Format 'yyyyMMdd-HHmmss'"') do set "STAMP=%%I"
set "OUT_DIR=results\reports-%STAMP%"
mkdir "%OUT_DIR%"

for %%T in (CategoryPartition Combinatorial Metamorphic) do (
    for /L %%R in (1,1,%RUNS%) do call :runOne %%T %%R
)

echo.
echo Calculating averages...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$c = Get-Content -LiteralPath '%~f0' -Raw; iex ($c -split '#POWERSHELL-PART#')[-1]"

echo.
echo Done. All reports saved to: %OUT_DIR%
pause
exit /b


rem ---------------------------------------------------------------------------
rem One run of one technique.  %1 = technique name, %2 = run number
rem ---------------------------------------------------------------------------
:runOne
set "TECH=%~1"
set "RUN=%~2"
echo.
echo ===== %TECH% - run %RUN% of %RUNS% =====
call mvn -q clean test "-Dtest=*%TECH%Test" "-Dmaven.test.failure.ignore=true" "-Dsurefire.reportFormat=plain"

if not exist "target\surefire-reports\TEST-*.xml" (
    echo WARNING: no test reports for %TECH% run %RUN% - check the Maven output above
    exit /b
)

mkdir "%OUT_DIR%\%TECH%\run%RUN%"
copy /Y "target\surefire-reports\*.txt" "%OUT_DIR%\%TECH%\run%RUN%\" >nul
copy /Y "target\surefire-reports\TEST-*.xml" "%OUT_DIR%\%TECH%\run%RUN%\" >nul

if "%RUN%"=="1" if exist "target\site\jacoco" xcopy /E /I /Y "target\site\jacoco" "%OUT_DIR%\%TECH%\jacoco\" >nul
exit /b


rem ---------------------------------------------------------------------------
rem Everything below the marker is PowerShell, run once at the end
rem (it reads the TEST-*.xml files of all runs and writes the CSV files).
rem ---------------------------------------------------------------------------
#POWERSHELL-PART#
$out = $env:OUT_DIR
$inv = [Globalization.CultureInfo]::InvariantCulture

$rows = foreach ($techDir in Get-ChildItem -LiteralPath $out -Directory) {
    foreach ($runDir in Get-ChildItem -LiteralPath $techDir.FullName -Directory -Filter 'run*') {
        foreach ($file in Get-ChildItem -LiteralPath $runDir.FullName -Filter 'TEST-*.xml') {
            $suite = ([xml](Get-Content -LiteralPath $file.FullName -Raw)).testsuite
            [pscustomobject]@{
                Technique = $techDir.Name
                Run       = $runDir.Name
                Class     = $suite.name
                Tests     = [int]$suite.tests
                Failures  = [int]$suite.failures
                Errors    = [int]$suite.errors
                TimeSec   = [double]::Parse($suite.time, $inv)
            }
        }
    }
}

if (-not $rows) { Write-Host 'No test reports found - nothing to summarise.'; return }

$rows | Export-Csv -LiteralPath (Join-Path $out 'times.csv') -NoTypeInformation

# Per technique: total time of each run = sum of its 2 classes
$summary = foreach ($tech in $rows | Group-Object Technique) {
    $runTotals = foreach ($run in $tech.Group | Group-Object Run) { ($run.Group | Measure-Object TimeSec -Sum).Sum }
    $stats     = $runTotals | Measure-Object -Average -Minimum -Maximum
    $firstRun  = $tech.Group | Where-Object Run -eq 'run1'
    $tests     = ($firstRun | Measure-Object Tests -Sum).Sum
    [pscustomobject]@{
        Technique    = $tech.Name
        Runs         = $stats.Count
        Tests        = $tests
        NotPassing   = ($firstRun | Measure-Object Failures -Sum).Sum + ($firstRun | Measure-Object Errors -Sum).Sum
        AvgSec       = [math]::Round($stats.Average, 4)
        MinSec       = [math]::Round($stats.Minimum, 4)
        MaxSec       = [math]::Round($stats.Maximum, 4)
        AvgMsPerTest = [math]::Round($stats.Average * 1000 / $tests, 3)
    }
}
$summary | Export-Csv -LiteralPath (Join-Path $out 'summary.csv') -NoTypeInformation

# Per test class
$byClass = foreach ($cls in $rows | Group-Object Technique, Class) {
    $stats = $cls.Group | Measure-Object TimeSec -Average -Minimum -Maximum
    [pscustomobject]@{
        Technique  = $cls.Group[0].Technique
        Class      = $cls.Group[0].Class
        Runs       = $stats.Count
        Tests      = $cls.Group[0].Tests
        NotPassing = $cls.Group[0].Failures + $cls.Group[0].Errors
        AvgSec     = [math]::Round($stats.Average, 4)
        MinSec     = [math]::Round($stats.Minimum, 4)
        MaxSec     = [math]::Round($stats.Maximum, 4)
    }
}
$byClass | Export-Csv -LiteralPath (Join-Path $out 'summary-by-class.csv') -NoTypeInformation

Write-Host ''
Write-Host 'Per technique:'
$summary | Format-Table -AutoSize | Out-String | Write-Host
Write-Host 'Per test class:'
$byClass | Format-Table -AutoSize | Out-String | Write-Host
