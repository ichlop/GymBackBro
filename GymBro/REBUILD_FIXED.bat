@echo off
echo.
echo ============================================
echo      GymBro Project Rebuild
echo ============================================
echo.

REM Change to project directory
cd /d "C:\Users\ichlopts\IdeaProjects\GymBro\GymBro"

REM Clean and build
echo Building project...
call mvn clean package -DskipTests -q

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================
    echo      BUILD SUCCESSFUL!
    echo ============================================
    echo.
    echo JAR file created at:
    echo target/demo-0.0.1-SNAPSHOT.jar
    echo.
    echo To run the application, execute:
    echo java -jar target/demo-0.0.1-SNAPSHOT.jar
    echo.
    pause
) else (
    echo.
    echo ============================================
    echo      BUILD FAILED!
    echo ============================================
    echo.
    pause
)
