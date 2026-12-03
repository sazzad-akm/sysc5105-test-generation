@echo off
rem Runs all 6 test suites together and generates combined Surefire + JaCoCo reports.

cd /d "%~dp0"

set "JAVA_HOME=C:\Users\akmsa\AppData\Local\Programs\Eclipse Adoptium\jdk-11.0.32.101-hotspot"
set "PATH=%JAVA_HOME%\bin;C:\Tools\apache-maven-3.9.16\bin;%PATH%"

call mvn clean test "-Dmaven.test.failure.ignore=true" "-Dsurefire.reportFormat=plain"

echo.
echo Done.
echo Surefire reports : target\surefire-reports\
echo JaCoCo HTML      : target\site\jacoco\index.html
echo JaCoCo CSV       : target\site\jacoco\jacoco.csv
pause