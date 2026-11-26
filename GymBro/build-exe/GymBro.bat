@echo off
REM GymBro Desktop Application Launcher
REM This batch file launches the GymBro application

setlocal enabledelayedexpansion

REM Get the directory where this batch file is located
set SCRIPT_DIR=%~dp0

REM Set paths
set JAR_FILE=%SCRIPT_DIR%..\target\demo-0.0.1-SNAPSHOT.jar
set APP_TITLE=GymBro - Gym Management System

REM Check if JAR exists
if not exist "%JAR_FILE%" (
    echo Error: JAR file not found at %JAR_FILE%
    echo.
    echo Please ensure you have built the project with: mvn clean package
    pause
    exit /b 1
)

REM Check if Java is available
java -version >nul 2>&1
if errorlevel 1 (
    echo Error: Java is not installed or not in PATH
    pause
    exit /b 1
)

REM Launch the application
echo Launching %APP_TITLE%...
echo.

REM Change to the script directory
cd /d "%SCRIPT_DIR%.."

REM Run Java with the JAR
java -jar "%JAR_FILE%" %*

if errorlevel 1 (
    echo.
    echo Error: Application failed to start
    pause
    exit /b 1
)

endlocal
