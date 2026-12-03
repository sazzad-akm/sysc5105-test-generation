@echo off
rem Runs every test class in src\test\java, one class at a time.
rem Results: target\surefire-reports\  Coverage: target\site\jaco
co\index.html

cd /d "%~dp0"

rem Use JDK 11 and Maven 3.9 (same as the VS Code terminal)
set "JAVA_HOME=C:\Users\akmsa\AppData\Local\Programs\Eclipse Adoptium\jdk-11.0.32.101-hotspot"
set "PATH=%JAVA_HOME%\bin;C:\Tools\apache-maven-3.9.16\bin;%PATH%"

set "OPTS="-Dmaven.test.failure.ignore=true" "-Dsurefire.reportFormat=plain""

rem First run uses clean so old results and coverage are removed
::call mvn clean test "-Dtest=QuadraticCombinatorialTest" %OPTS% 2>nul
::call mvn test "-Dtest=DateHelperCombinatorialTest" %OPTS% 2>nul

::call mvn test "-Dtest=QuadraticCategoryPartitionTest" %OPTS% 2>nul
::call mvn test "-Dtest=DateHelperCategoryPartitionTest" %OPTS% 2>nul

::call mvn test "-Dtest=QuadraticMetamorphicTest" %OPTS% 2>nul
call mvn clean test "-Dtest=DateHelperMetamorphicTest" %OPTS% 2>nul

echo.
echo Done. See target\surefire-reports\ and target\site\jacoco\index.html
pause
