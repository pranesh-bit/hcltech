@echo off
setlocal
cd /d "%~dp0"

set MODE=%1
if "%MODE%"=="" set MODE=--app

echo ================================================================================
echo   Compiling and Running Day 11: Prompt and Review Drill (Student and StudentService)
echo   Target: %MODE%
echo ================================================================================

if not exist out mkdir out
javac -d out src\com\insurance\promptreview\model\*.java src\com\insurance\promptreview\service\*.java src\com\insurance\promptreview\app\*.java
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Direct javac compilation failed!
    exit /b %ERRORLEVEL%
)

if "%MODE%"=="--test" (
    echo Running Maven Unit Tests...
    call mvn test
) else (
    java -cp out com.insurance.promptreview.app.StudentApplication
)

echo.
echo ================================================================================
echo                     EXECUTION COMPLETED
echo ================================================================================
endlocal
