@echo off
setlocal
cd /d "%~dp0"

set MODE=%1
if "%MODE%"=="" set MODE=--app

echo ================================================================================
echo   Compiling and Running Day 12: A1 Core Java Practical (Insurance System)
echo   Target: %MODE%
echo ================================================================================

if not exist out mkdir out
javac -d out src\com\insurance\claims\model\*.java src\com\insurance\claims\exception\*.java src\com\insurance\claims\repository\*.java src\com\insurance\claims\service\*.java src\com\insurance\claims\app\*.java
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Direct javac compilation failed!
    exit /b %ERRORLEVEL%
)

if "%MODE%"=="--test" (
    echo Running Maven Unit Tests...
    call mvn test
) else (
    java -cp out com.insurance.claims.app.InsuranceApplication
)

echo.
echo ================================================================================
echo                     EXECUTION COMPLETED
echo ================================================================================
endlocal
