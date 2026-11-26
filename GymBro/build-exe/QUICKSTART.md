# GymBro Desktop Application - Quick Start Guide

## ⚡ 30-Second Setup

### Step 1: Build the Application
```powershell
cd ..
mvn clean package -DskipTests
```

### Step 2: Launch GymBro
**Option A: Simple Launch**
- Double-click `GymBro.bat` in this folder

**Option B: Silent Launch**
- Double-click `GymBro.vbs` (no command window)

**Option C: Desktop Shortcut**
```powershell
.\create-shortcut.ps1
```
Then double-click the shortcut on your desktop

## 🚀 What Happens When You Launch

1. **Application Starts** - GymBro server starts on `http://localhost:8080`
2. **Browser Opens** - Automatically opens your default browser
3. **Admin Panel** - Access at `http://localhost:8080/admin` (requires admin login)
4. **User Portal** - Public pages available immediately

## 🔑 Default Credentials

**Admin User:**
- Username: `admin`
- Password: `admin`

**Athlete User:**
- Username: `athlete`
- Password: `athlete`

## 📝 First Time Usage

1. Click "Login/Signup" button
2. Enter credentials above
3. Explore the dashboard:
   - **Admin:** Manage rooms, athletes, trainers, pages
   - **Athlete:** Reserve rooms, check schedule

## 🔧 Troubleshooting

### "Java is not installed"
- Download Java from: https://www.java.com/en/download/
- Install Java Runtime Environment (JRE)
- Restart the application

### "Port 8080 already in use"
- Another application is using port 8080
- Kill the process or change the port in `application.properties`

### "Connection refused"
- Application may still be starting
- Wait 5-10 seconds and refresh your browser

## 📂 File Locations

```
build-exe/
  ├── GymBro.bat              ← Launch script
  ├── GymBro.vbs              ← Silent launcher
  ├── create-shortcut.ps1     ← Desktop shortcut creator
  ├── build-installer.ps1     ← Professional installer builder
  └── README.md               ← Full documentation

../target/
  └── demo-0.0.1-SNAPSHOT.jar ← Application JAR
```

## 💾 Stopping the Application

- Close the browser tab
- Close the command window (if using GymBro.bat)
- Or use Ctrl+C in the command window

## 🎯 Next Steps

1. **Create a desktop shortcut:**
   ```powershell
   .\create-shortcut.ps1
   ```

2. **Share with others:**
   - Just share the `GymBro.bat` file
   - They need Java installed (or bundle Java with jpackage)

3. **Build professional installer:**
   ```powershell
   .\build-installer.ps1 -Method jpackage
   ```
   (Requires WiX Toolset for .exe installer)

## 📞 Support

For issues, check the logs:
- Application logs appear in the console window
- Errors will be shown with details

---

**Enjoy GymBro! 💪**
