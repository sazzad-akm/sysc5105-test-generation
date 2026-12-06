@echo off
cd /d "%~dp0"

set "JAVA_HOME=C:\Users\akmsa\AppData\Local\Programs\Eclipse Adoptium\jdk-11.0.32.101-hotspot"
set "PATH=%JAVA_HOME%\bin;C:\Tools\apache-maven-3.9.16\bin;%PATH%"

call mvn clean test "-Dmaven.test.failure.ignore=true" "-Dsurefire.reportFormat=plain"

rem Generate clean timestamp using PowerShell (avoids deprecated wmic issues)
for /f %%I in ('powershell -NoProfile -Command "Get-Date -Format 'yyyyMMdd-HHmmss'"') do set "STAMP=%%I"
set "RUN_DIR=results\run-%STAMP%"

mkdir "%RUN_DIR%\surefire-reports"
mkdir "%RUN_DIR%\jacoco"
copy /Y "target\surefire-reports\*.txt" "%RUN_DIR%\surefire-reports\" >nul
copy /Y "target\surefire-reports\TEST-*.xml" "%RUN_DIR%\surefire-reports\" >nul
xcopy /E /I /Y "target\site\jacoco" "%RUN_DIR%\jacoco\" >nul

echo.
echo Done. Saved safely to: %RUN_DIR%
pause