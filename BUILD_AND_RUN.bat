@echo off
REM GymBro Build and Run Script

echo ========================================
echo GymBro - Build and Run Backend
echo ========================================
echo.

cd /d "C:\Users\ichlopts\IdeaProjects\GymBro\GymBro"

echo [1/3] Cleaning project...
call mvnw.cmd clean

if %ERRORLEVEL% NEQ 0 (
    echo Error during clean. Exiting.
    exit /b 1
)

echo [2/3] Compiling...
call mvnw.cmd compile

if %ERRORLEVEL% NEQ 0 (
    echo Error during compile. Exiting.
    exit /b 1
)

echo [3/3] Building package...
call mvnw.cmd package

if %ERRORLEVEL% NEQ 0 (
    echo Error during package. Exiting.
    exit /b 1
)

echo.
echo ========================================
echo Build Successful!
echo ========================================
echo.
echo Running application...
echo.

java -jar target/demo-0.0.1-SNAPSHOT.jar

pause
