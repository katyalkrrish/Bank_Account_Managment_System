@echo off
echo Building and running Bank Account Management System with Oracle Database...
echo.

REM Check if Maven is available
mvn --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Maven is not installed or not in PATH
    echo Please install Maven from https://maven.apache.org/download.cgi
    echo and ensure it's added to your system PATH
    pause
    exit /b 1
)

echo Checking Oracle Database connection...
echo Please ensure Oracle Database is running and accessible at localhost:1521:XE
echo Default credentials: bankuser/bankpass
echo.
echo If you haven't set up Oracle Database yet, please see ORACLE_SETUP.md
echo.
pause

echo Cleaning and compiling the project...
mvn clean compile
if %errorlevel% neq 0 (
    echo Build failed!
    pause
    exit /b 1
)

echo.
echo Starting the Bank Account Management System...
echo The application will connect to Oracle Database and initialize the schema.
echo.
mvn spring-boot:run

pause