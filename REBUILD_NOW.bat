@echo off
REM Rebuild after fixing HTTPS issue

echo Rebuilding GymBro...
cd /d "C:\Users\ichlopts\IdeaProjects\GymBro\GymBro"

echo Cleaning old build...
mvnw.cmd clean

echo Compiling...
mvnw.cmd compile

echo Packaging...
mvnw.cmd package

echo Done! Now run:
echo java -jar target/demo-0.0.1-SNAPSHOT.jar

pause
