@echo off
REM ============================================================
REM EventHub - Run Script (Windows)
REM ============================================================
REM This compiles and runs the backend server.
REM Make sure you have:
REM   1. JDK 11+ installed (run "java -version" to check)
REM   2. mysql-connector-j-*.jar placed in the lib\ folder
REM   3. MySQL running with event_management_db created (see database\schema.sql)
REM ============================================================

echo Compiling Java source files...
if not exist bin mkdir bin

dir /s /b src\*.java > sources.txt
javac -cp "lib/*" -d bin @sources.txt

if %errorlevel% neq 0 (
    echo Compilation failed. Fix errors above and try again.
    pause
    exit /b 1
)

echo Compilation successful. Starting server...
echo.

java -cp "bin;lib/*" com.eventmanagement.server.Main

pause
