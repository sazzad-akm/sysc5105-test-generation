@echo off
cd /d "%~dp0"

if not defined JAVA_HOME (echo Please set JAVA_HOME to a JDK 11 folder & pause & exit /b 1)
set "PATH=%JAVA_HOME%\bin;%PATH%"
where mvn >nul 2>nul || (echo Please add the Maven bin folder to PATH & pause & exit /b 1)
set "JAVA_TOOL_OPTIONS=-Duser.language=en -Duser.country=CA -Duser.timezone=America/Toronto"

for /f %%I in ('powershell -NoProfile -Command "Get-Date -Format 'yyyyMMdd-HHmmss'"') do set "STAMP=%%I"
set "PIT_DIR=results\pit-%STAMP%"
mkdir "%PIT_DIR%"

echo [1/7] Compiling project...
call mvn clean test-compile
if errorlevel 1 (echo Compile failed & pause & exit /b 1)

echo [2/7] DateHelper - Category-Partition...
if exist "target\pit-reports" rmdir /S /Q "target\pit-reports"
call mvn org.pitest:pitest-maven:mutationCoverage "-DtargetClasses=com.fastaccess.tfl.helper.DateHelper" "-DtargetTests=*DateHelper*CategoryPartitionTest*" "-DoutputFormats=HTML,CSV" "-DexcludedGroups=observed-failure"
mkdir "%PIT_DIR%\DateHelper-CategoryPartition"
xcopy /E /I /Y "target\pit-reports" "%PIT_DIR%\DateHelper-CategoryPartition\" >nul

echo [3/7] DateHelper - Combinatorial...
if exist "target\pit-reports" rmdir /S /Q "target\pit-reports"
call mvn org.pitest:pitest-maven:mutationCoverage "-DtargetClasses=com.fastaccess.tfl.helper.DateHelper" "-DtargetTests=*DateHelper*Combinatorial*" "-DoutputFormats=HTML,CSV" "-DexcludedGroups=observed-failure"
mkdir "%PIT_DIR%\DateHelper-Combinatorial"
xcopy /E /I /Y "target\pit-reports" "%PIT_DIR%\DateHelper-Combinatorial\" >nul

echo [4/7] DateHelper - Metamorphic...
if exist "target\pit-reports" rmdir /S /Q "target\pit-reports"
call mvn org.pitest:pitest-maven:mutationCoverage "-DtargetClasses=com.fastaccess.tfl.helper.DateHelper" "-DtargetTests=*DateHelper*Metamorphic*" "-DoutputFormats=HTML,CSV" "-DexcludedGroups=observed-failure"
mkdir "%PIT_DIR%\DateHelper-Metamorphic"
xcopy /E /I /Y "target\pit-reports" "%PIT_DIR%\DateHelper-Metamorphic\" >nul

echo [5/7] Quadratic - Category-Partition...
if exist "target\pit-reports" rmdir /S /Q "target\pit-reports"
call mvn org.pitest:pitest-maven:mutationCoverage "-DtargetClasses=Quadratic" "-DtargetTests=*Quadratic*CategoryPartitionTest*" "-DoutputFormats=HTML,CSV" "-DexcludedGroups=observed-failure"
mkdir "%PIT_DIR%\Quadratic-CategoryPartition"
xcopy /E /I /Y "target\pit-reports" "%PIT_DIR%\Quadratic-CategoryPartition\" >nul

echo [6/7] Quadratic - Combinatorial...
if exist "target\pit-reports" rmdir /S /Q "target\pit-reports"
call mvn org.pitest:pitest-maven:mutationCoverage "-DtargetClasses=Quadratic" "-DtargetTests=*Quadratic*Combinatorial*" "-DoutputFormats=HTML,CSV" "-DexcludedGroups=observed-failure"
mkdir "%PIT_DIR%\Quadratic-Combinatorial"
xcopy /E /I /Y "target\pit-reports" "%PIT_DIR%\Quadratic-Combinatorial\" >nul

echo [7/7] Quadratic - Metamorphic...
if exist "target\pit-reports" rmdir /S /Q "target\pit-reports"
call mvn org.pitest:pitest-maven:mutationCoverage "-DtargetClasses=Quadratic" "-DtargetTests=*Quadratic*Metamorphic*" "-DoutputFormats=HTML,CSV" "-DexcludedGroups=observed-failure"
mkdir "%PIT_DIR%\Quadratic-Metamorphic"
xcopy /E /I /Y "target\pit-reports" "%PIT_DIR%\Quadratic-Metamorphic\" >nul

echo.
echo All 6 PIT reports saved to: %PIT_DIR%
pause