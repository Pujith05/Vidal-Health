@echo off
echo Building and Running Webhook App...
echo Ensure you have Maven (mvn) and Java installed and in your PATH.
echo.

call mvn spring-boot:run

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ----------------------------------------------------------------------
    echo ERROR: Failed to run with Maven. 
    echo Please verify that:
    echo 1. You have Maven installed (type 'mvn -version' in cmd to check)
    echo 2. You have Java installed (type 'java -version' in cmd to check)
    echo ----------------------------------------------------------------------
    pause
    exit /b %ERRORLEVEL%
)

pause
