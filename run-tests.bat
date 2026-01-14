@echo off
echo === Running HyVoltage Integration Tests ===
echo.

REM Compile the test
call gradlew.bat compileTestJava --quiet

REM Run with Java 25
java -cp "build\classes\java\main;build\classes\java\test" games.bangplays.hyvoltage.HyVoltageIntegrationTest

echo.
echo === Tests Complete ===
pause
