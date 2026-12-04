@echo off
setlocal
cd /d "%~dp0"

set MODE=%1
if "%MODE%"=="" set MODE=--app

echo ================================================================================
echo   Compiling and Running Day 17: Java 9-21 Modern APIs Lab
echo   Target: %MODE%
echo ================================================================================

if not exist out mkdir out
javac --release 21 -d out src\com\insurance\modernjava\shape\*.java src\com\insurance\modernjava\insurance\*.java src\com\insurance\modernjava\*.java
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Direct javac compilation failed!
    exit /b %ERRORLEVEL%
)

if "%MODE%"=="--test" (
    echo Running Maven Unit Tests...
    call mvn test
) else (
    java -cp out com.insurance.modernjava.ModernJavaLab
)

echo.
echo ================================================================================
echo                     EXECUTION COMPLETED
echo ================================================================================
endlocal
