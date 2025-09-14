# PowerShell script to build and run Bank Account Management System with Oracle Database

Write-Host "Building and running Bank Account Management System with Oracle Database..." -ForegroundColor Green
Write-Host ""

# Check if Maven is available
try {
    $mvnVersion = mvn --version 2>$null
    if ($LASTEXITCODE -ne 0) {
        throw "Maven not found"
    }
    Write-Host "Maven found, proceeding with build..." -ForegroundColor Yellow
} catch {
    Write-Host "Error: Maven is not installed or not in PATH" -ForegroundColor Red
    Write-Host "Please install Maven from https://maven.apache.org/download.cgi" -ForegroundColor Red
    Write-Host "and ensure it's added to your system PATH" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host "Oracle Database Setup Check:" -ForegroundColor Yellow
Write-Host "Please ensure Oracle Database is running and accessible at localhost:1521:XE" -ForegroundColor White
Write-Host "Default credentials: bankuser/bankpass" -ForegroundColor White
Write-Host ""
Write-Host "If you haven't set up Oracle Database yet, please see ORACLE_SETUP.md" -ForegroundColor Cyan
Write-Host ""
Read-Host "Press Enter to continue if Oracle Database is ready"

# Build the project
Write-Host "Cleaning and compiling the project..." -ForegroundColor Yellow
mvn clean compile

if ($LASTEXITCODE -ne 0) {
    Write-Host "Build failed!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "Starting the Bank Account Management System..." -ForegroundColor Green
Write-Host "The application will connect to Oracle Database and initialize the schema." -ForegroundColor White
Write-Host ""

# Run the application
mvn spring-boot:run

Read-Host "Press Enter to exit"