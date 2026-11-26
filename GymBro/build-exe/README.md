# GymBro Desktop Application - Windows EXE Build

This guide explains how to package GymBro as a standalone Windows .exe application.

## Quick Start (Option 1: Simple Batch Wrapper)

The simplest approach is to use the provided `GymBro.bat` file:

1. **Build the JAR first:**
   ```powershell
   cd ..
   mvn clean package -DskipTests
   ```

2. **Run GymBro.bat:**
   - Double-click `GymBro.bat` to launch the application
   - This creates an entry point that looks like a desktop application

## Professional Build (Option 2: jpackage with WiX)

For a proper Windows installer with Start Menu shortcuts:

### Prerequisites:
- Java 14+ (already installed: Java 17)
- WiX Toolset 3.x (download from https://wixtoolset.org/)

### Steps:

1. **Install WiX Toolset:**
   - Download: https://wixtoolset.org/docs/wixui/
   - Install: Run the installer and follow prompts

2. **Build the JAR:**
   ```powershell
   cd ..
   mvn clean package -DskipTests
   ```

3. **Run the jpackage PowerShell script:**
   ```powershell
   ./create-exe.ps1
   ```
   
   If you get execution policy error:
   ```powershell
   Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
   ./create-exe.ps1
   ```

4. **Find the installer:**
   - Check the `dist` folder for `GymBro-0.0.1.exe`
   - Run the installer to install GymBro on Windows

## Advanced: Manual jpackage Command

If the scripts don't work, run jpackage manually:

```powershell
$javaHome = "C:\Program Files\Amazon Corretto\jdk17.0.9_8"
$appDir = Get-Location

& "$javaHome\bin\jpackage" `
  --input "$appDir\target" `
  --name "GymBro" `
  --main-jar "demo-0.0.1-SNAPSHOT.jar" `
  --main-class "com.example.DemoApplication" `
  --type "exe" `
  --dest "$appDir\build-exe\dist" `
  --vendor "GymBro" `
  --app-version "0.0.1" `
  --win-dir-chooser `
  --win-menu `
  --win-console
```

## Troubleshooting

### Error: "jpackage not found"
- Ensure you're using Java 14+
- Check JAVA_HOME is set correctly: `echo $env:JAVA_HOME`

### Error: "WiX Toolset not found"
- Install WiX from https://wixtoolset.org/
- Or use Option 1 (Batch Wrapper) for a simpler solution

### Error: "JAR file not found"
- Run `mvn clean package -DskipTests` first in the parent directory

## Deployment

### Option 1: Batch File Wrapper
```
Distribution:
  - GymBro.bat (shortcut for users)
  - Requires: Java installed on user's machine

Installation:
  1. Copy GymBro.bat to user's desktop or Program Files
  2. Users double-click GymBro.bat to launch
```

### Option 2: Windows Installer
```
Distribution:
  - GymBro-0.0.1.exe (standalone installer)
  - No Java installation needed (JRE bundled)

Installation:
  1. Users run GymBro-0.0.1.exe
  2. Application installed to Program Files
  3. Start Menu shortcuts created
```

## Application Info

- **App Name:** GymBro
- **Version:** 0.0.1
- **Java Version:** 17 (LTS)
- **Main Class:** com.example.DemoApplication
- **Port:** 8080 (default Tomcat)
- **Access:** http://localhost:8080 (after launch)

## Next Steps

1. **Test the batch wrapper:**
   ```powershell
   .\GymBro.bat
   ```
   - Application should start and open a browser window

2. **Create shortcuts:**
   - Right-click on GymBro.bat
   - "Send to" → "Desktop (Create shortcut)"
   - Rename to "GymBro"

3. **Package for distribution:**
   - Option 1: Distribute GymBro.bat + launch instructions
   - Option 2: Build proper installer with jpackage
