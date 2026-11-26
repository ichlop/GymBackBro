# 🚀 START HERE - Mobile Testing Guide

**Ακριβά βήματα για iOS & Android testing**

---

## ⚡ QUICK SETUP (10 λεπτά)

### Βήμα 1: Backend Build & Run (2 λεπτά)

```
OPTION A (EASY): Double-click αυτό το file
→ BUILD_AND_RUN.bat

OPTION B (Manual):
→ Open PowerShell/CMD
→ cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro
→ mvnw.cmd clean package
→ java -jar target/demo-0.0.1-SNAPSHOT.jar
```

**Περίμενε να δεις**: `Started [application] in X seconds`

### Βήμα 2: Ρύθμιση Mobile App (3 λεπτά)

**Στο Windows CMD/PowerShell:**
```bash
cd C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app

# Βρες IP του Computer
ipconfig

# Αναζήτησε: IPv4 Address: 192.168.X.X
# π.χ: 192.168.1.45

# Δημιούργησε .env file με αυτό:
# (αντικατέστησε το 192.168.1.45 με δικό σου IP)
echo API_BASE_URL=http://192.168.1.45:8080 > .env

# Download dependencies
flutter pub get
```

### Βήμα 3: Φτιάξε Device/Emulator (3-5 λεπτά)

**OPTION A: Android Emulator (Εύκολο)**
```
1. Άνοιξε: Android Studio
2. Κάνε κλικ: Device Manager
3. Κάνε κλικ: Create Device
4. Δώσε όνομα: GymBro_Test
5. Device: Pixel 5 (ή άλλο)
6. API Level: 30+
7. Click Finish
8. Double-click το device για να ξεκινήσει
```

**OPTION B: Real Android Device**
```
1. Settings → About Phone → Tap Build Number 7 times
2. Settings → Developer Options → Enable USB Debugging
3. Connect με USB cable
4. Άνοιξε PowerShell: adb devices
5. Θα δεις device να εμφανίζεται
```

**OPTION C: iOS Simulator (ΜΟΝΟ Mac)**
```
open -a Simulator
```

**OPTION D: Real iPhone (ΜΟΝΟ Mac)**
```
1. Settings → Privacy & Security → Developer Mode (iOS 16+)
2. Enable
3. Restart phone
4. USB cable
5. Approve στο phone
```

### Βήμα 4: Run App (5-10 λεπτά - first time slower)

```bash
cd C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app

flutter run

# Περίμενε: Το app θα εμφανιστεί στο device/emulator
# Θα δεις login screen
```

### Βήμα 5: Test Login ✅

```
Username: john_doe
Password: StrongPass123!
```

**Αν όλα καλά**: Θα δεις home page! 🎉

---

## 📝 Android Emulator - Λεπτομέρειες

### Δημιουργία Emulator
```
Android Studio Menu:
→ Tools
→ Device Manager
→ Create Device
→ Select Pixel 5
→ Select API 30 (or higher)
→ Click Finish
```

### Ξεκίνημα Emulator
```
Android Studio:
→ Device Manager
→ Double-click GymBro_Test

ή terminal:
emulator -avd GymBro_Test
```

### Σωστό .env για Emulator
```bash
# Android emulator needs this special IP
API_BASE_URL=http://10.0.2.2:8080
```

### Run App σε Emulator
```bash
cd gymbro_app
flutter run

# Θα ρωτήσει: Select which device?
# Επέλεξε το emulator
```

---

## 📱 Real Android Device

### Enable Developer Mode
```
1. Settings
2. About Phone
3. Find "Build Number"
4. Tap 7 times (rapid)
5. Notification: "You are now a developer"
```

### Enable USB Debugging
```
1. Settings
2. Developer Options (now visible)
3. Enable "USB Debugging"
4. Enable "USB Installation"
```

### Connect to Computer
```
1. USB cable
2. Open PowerShell
3. adb devices
4. Should show device

On phone: "Allow USB debugging?" → Tap Allow
```

### Find PC IP
```bash
ipconfig

# Look for: IPv4 Address: 192.168.X.X
# Example: 192.168.1.45
```

### Configure .env
```bash
echo API_BASE_URL=http://192.168.1.45:8080 > .env
# Replace 192.168.1.45 with your actual IP
```

### Run App
```bash
flutter run
# Select the device when prompted
```

---

## 🍎 iOS Setup (ΜΟΝΟ Mac)

### iOS Simulator

**Open Simulator:**
```bash
open -a Simulator
```

**Configure .env:**
```bash
echo API_BASE_URL=http://localhost:8080 > .env
```

**Run App:**
```bash
cd gymbro_app
flutter run
# App will appear in simulator
```

### Real iPhone

**Enable Developer Mode (iOS 16+):**
```
1. Settings
2. Privacy & Security
3. Developer Mode
4. Enable toggle
5. Restart phone
```

**Connect:**
```
1. USB cable to Mac
2. On iPhone: "Trust this computer?" → Trust
3. Xcode will detect device
```

**Find Mac IP:**
```bash
ifconfig | grep "inet "
# inet 192.168.X.X (use this)
```

**Configure .env:**
```bash
echo API_BASE_URL=http://192.168.X.X:8080 > .env
# Replace with your actual IP
```

**Run App:**
```bash
flutter run
```

---

## 🧪 Testing

### Login Test
```
Username: john_doe
Password: StrongPass123!

Expected: Home page appears ✅
```

### Error Test
```
Username: invalid
Password: wrong

Expected: Error message ❌
```

### SQL Injection Test
```
Username: admin' OR '1'='1'--
Password: anything

Expected: Error (blocked) ✅
```

---

## 🐛 Troubleshooting

### "Connection refused"
```
CAUSE: Backend not running
FIX: Run: java -jar target/demo-0.0.1-SNAPSHOT.jar
```

### "Cannot reach server"
```
CAUSE: Wrong IP in .env
FIX: 
1. ipconfig (get PC IP)
2. Update .env
3. flutter run
```

### "flutter: command not found"
```
CAUSE: Flutter not in PATH
FIX: 
1. Find Flutter: where flutter
2. Or use full path: C:\path\to\flutter\bin\flutter run
```

### "Device not found"
```
CAUSE: Emulator not running or device not connected
FIX:
1. Emulator: Open Device Manager, double-click device
2. Device: adb devices (should show device)
```

### "Gradle build failed"
```
FIX:
1. flutter clean
2. flutter pub get
3. flutter run
```

### "Build failed" (iOS)
```
FIX:
1. cd ios
2. pod install
3. cd ..
4. flutter run
```

---

## 🏃 Super Quick Checklist

- [ ] Backend running (see "Started...")
- [ ] Device/Emulator ready
- [ ] .env file created
- [ ] PC IP in .env
- [ ] `flutter pub get` done
- [ ] `flutter run` building
- [ ] App appears on screen
- [ ] Login button visible
- [ ] Can login

---

## 📊 IP Address Reference

| Platform | Backend IP | .env URL |
|----------|-----------|----------|
| Android Emulator (PC Backend) | Special | `http://10.0.2.2:8080` |
| Real Android (WiFi) | PC IP | `http://192.168.X.X:8080` |
| iOS Simulator (Mac Backend) | localhost | `http://localhost:8080` |
| Real iPhone (WiFi) | Mac IP | `http://192.168.X.X:8080` |

---

## 🎯 STEP-BY-STEP for Android Emulator

**This is the EASIEST path if you don't have a device:**

```
1. Double-click: BUILD_AND_RUN.bat
   → Backend starts, wait for "Started"
   
2. Android Studio → Device Manager → Create Device
   → Pixel 5, API 30+, Finish
   
3. Android Studio → Device Manager → Double-click device
   → Emulator opens, wait 1 minute
   
4. PowerShell:
   cd C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app
   echo API_BASE_URL=http://10.0.2.2:8080 > .env
   flutter pub get
   flutter run
   
5. Wait 2-5 minutes for build
   
6. Enter credentials:
   Username: john_doe
   Password: StrongPass123!
   
7. If login works → Success! 🎉
```

---

## ✅ Success Criteria

You're done when:
- ✅ Login screen appears
- ✅ Can login with john_doe/StrongPass123!
- ✅ App redirects to home page
- ✅ Invalid login shows error
- ✅ No crashes in logs

---

## 📞 Need More Help?

- Full Guide: `MOBILE_TESTING_GUIDE.md`
- Backend Setup: `HTTPS_SETUP_GUIDE.md`
- Security Tests: `SECURITY_TESTING_RESULTS.md`

---

## ⏱️ Timing

- Backend build: 5-10 minutes
- Device setup: 5 minutes
- App first build: 5-10 minutes
- Testing: 5-10 minutes
- **Total: ~30 minutes**

---

**Ready? Let's go! 🚀**

Just follow one of these paths and you'll have the app running!
