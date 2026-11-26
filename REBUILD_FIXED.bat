@echo off
REM Rebuild after fixing issues

echo =========================================
echo Rebuilding GymBro (Fixed)
echo =========================================
echo.

cd /d "C:\Users\ichlopts\IdeaProjects\GymBro\GymBro"

echo [1/3] Cleaning...
call mvnw.cmd clean

if %ERRORLEVEL% NEQ 0 (
    echo ERROR during clean
    pause
    exit /b 1
)

echo [2/3] Compiling...
call mvnw.cmd compile

if %ERRORLEVEL% NEQ 0 (
    echo ERROR during compile
    pause
    exit /b 1
)

echo [3/3] Packaging...
call mvnw.cmd package -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo ERROR during package
    pause
    exit /b 1
)

echo.
echo =========================================
echo BUILD SUCCESSFUL!
echo =========================================
echo.
echo Now you can run:
echo cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro
echo java -jar target/demo-0.0.1-SNAPSHOT.jar
echo.
echo Then open: http://localhost:8080/
echo.

pause
