@echo off
cd /d "%~dp0"

set "JAVA_HOME=C:\Users\akmsa\AppData\Local\Programs\Eclipse Adoptium\jdk-11.0.32.101-hotspot"
set "PATH=%JAVA_HOME%\bin;C:\Tools\apache-maven-3.9.16\bin;%PATH%"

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