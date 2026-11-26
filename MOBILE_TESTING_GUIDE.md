# 📱 GymBro Mobile Testing Guide - iPhone & Android

**Date**: October 19, 2026  
**Platform**: iOS (iPhone) & Android  
**Status**: Ready for Testing

---

## 🎯 Γρήγορη Περίληψη

Θα δοκιμάσεις το mobile app σε:
- ✅ iPhone (iOS)
- ✅ Android device ή emulator

Αν δεν έχεις device, μπορείς να χρησιμοποιήσεις simulators/emulators.

---

## 📋 Prerequisites - Τι χρειάζεσαι

### Στο Mac (για iOS)
- [x] macOS (Big Sur or newer)
- [x] Xcode 13+ (από App Store)
- [x] CocoaPods
- [x] iPhone με iOS 12+

### Για Android
- [x] Android Studio
- [x] Android SDK (API level 21+)
- [x] Emulator ή Android device με Android 5.0+
- [x] USB cable (για device)

### Και στα δύο
- [x] Flutter SDK ✅ (πρέπει να έχεις ήδη)
- [x] Dart SDK ✅ (έρχεται με Flutter)
- [x] Git ✅ (για code)

---

## 🔧 STEP 1: Setup Environment

### 1.1 Έλεγχος Flutter Installation

```bash
# Πήγαινε στο project directory
cd C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app

# Έλεγχος Flutter
flutter --version
# Expected: Flutter 3.x.x

# Έλεγχος Dart
dart --version
# Expected: Dart 3.x.x
```

### 1.2 Κατεβάσου Dependencies

```bash
# Πήγαινε στο mobile directory
cd gymbro_app

# Κατεβάσου όλα τα packages
flutter pub get

# Expected output:
# Running "flutter pub get" in gymbro_app...
# Running "dart pub get" in gymbro_app...
# [lots of packages]
# Process finished with exit code 0
```

### 1.3 Έλεγχος Doctor

```bash
# Έλεγχος setup
flutter doctor

# Expected: 
# [✓] Flutter (Channel stable, 3.x.x)
# [✓] Android toolchain
# [✓] Xcode (για iOS αν είσαι σε Mac)
# [✓] Connected device (ή Android/iOS emulator)
```

---

## 📱 STEP 2: Ρύθμιση Android

### 2.1 Android Emulator (Εύκολη Δοκιμή - Χωρίς Device)

#### Δημιουργία Emulator
```bash
# Άνοιξε Android Studio
# ή απευθείας:
emulator -list-avds

# Δημιουργία νέου emulator:
# File → Device Manager → Create Device
# Όνομα: GymBro_Test
# Device: Pixel 5 (ή άλλο)
# API Level: 30 (ή ψηλότερο)
# Click "Finish"
```

#### Εκκίνηση Emulator
```bash
# Από command line
emulator -avd GymBro_Test

# ή κάνε double-click στο Android Studio Device Manager
```

**Περίμενε**: Το emulator θα ανοίξει σε 30-60 δευτερόλεπτα

### 2.2 Πραγματικό Android Device

#### Ενεργοποίηση Developer Mode
1. Πήγαινε: **Settings → About Phone**
2. Βρες "Build Number"
3. Πάτησε 7 φορές (rapid clicks)
4. θα δεις: "You are now a developer"

#### Ενεργοποίηση USB Debugging
1. Πήγαινε: **Settings → Developer Options**
2. Ενεργοποίησε: **USB Debugging**
3. **USB Installation**
4. **Install via USB**

#### Σύνδεση με Computer
```bash
# Σύνδεσε το device με USB cable

# Έλεγχος συνδέσεων
adb devices

# Expected:
# List of attached devices
# XXXXX device
```

**Σημαντικό**: Στο device θα σου ζητήσει να approve το computer - **πάτα "Allow"**

---

## 🍎 STEP 3: Ρύθμιση iOS

**Σημειώσεις**: iOS δουλεύει ΜΟΝΟ σε Mac

### 3.1 iOS Simulator (Εύκολη Δοκιμή)

```bash
# Άνοιξε iOS simulator
open -a Simulator

# ή
xcrun simctl list devices
# Βρες ένα device όπως "iPhone 14"

# Εκκίνηση συγκεκριμένου simulator
xcrun simctl boot "iPhone 14"
```

### 3.2 Πραγματικό iPhone

#### Ενεργοποίηση Developer Mode (iOS 16+)
1. **Settings → Privacy & Security → Developer Mode**
2. Ενεργοποίησε toggle
3. Κάνε restart
4. Approve notification

#### Ενεργοποίηση Xcode Development
1. Σύνδεσε iPhone με USB cable
2. Άνοιξε Xcode
3. **Window → Devices and Simulators**
4. Στο iPhone: **Trust** το computer

```bash
# Έλεγχος συνδέσης
xcrun xcode-select --print-path
# Expected: /Applications/Xcode.app/Contents/Developer
```

---

## 🚀 STEP 4: Backend Setup (Απαραίτητο!)

### 4.1 Βεβαιώσου ότι Backend Τρέχει

```bash
# Πήγαινε στο backend directory
cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro

# Έλεγχος application.properties
# Βεβαιώσου ότι έχει:
# server.ssl.enabled=true
# server.port=8443
# ή HTTP port 8080 για development

# Build
mvn clean package

# Run backend
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

**Περίμενε**: Θα πει "Started [application] in X seconds"

### 4.2 Έλεγχος Backend Connectivity

```bash
# Σε άλλο terminal, test connectivity
curl -k https://localhost:8443/
# ή αν είναι HTTP
curl http://localhost:8080/

# Expected: HTML response (Login page)
```

### 4.3 Διευθύνσεις Backend

Ανάλογα τι σύστημα χρησιμοποιείς:

| Περίπτωση | URL |
|----------|-----|
| Emulator Android → PC Backend | `http://10.0.2.2:8080` |
| Real Android → PC Backend (WiFi) | `http://192.168.X.X:8080` |
| iOS Simulator → PC Backend | `http://localhost:8080` |
| Real iPhone → PC Backend (WiFi) | `http://192.168.X.X:8080` |

**Σημαντικό**: Αν έχεις HTTPS, χρήσιμο για production αλλά περιπλοκό για local testing - χρησιμοποίησε HTTP για development.

---

## 📝 STEP 5: Configure Mobile App

### 5.1 Δημιούργησε .env File

```bash
# Πήγαινε στο mobile directory
cd gymbro_app

# Δημιούργησε .env file
echo "API_BASE_URL=http://10.0.2.2:8080" > .env
# (Για Android emulator)
```

**Επιλογές ανάλογα τι χρησιμοποιείς**:

#### Android Emulator
```env
API_BASE_URL=http://10.0.2.2:8080
```

#### Real Android Phone (WiFi)
```env
API_BASE_URL=http://192.168.1.100:8080
# Αντικατέστησε το 192.168.1.100 με το IP του PC σου
```

#### iOS Simulator
```env
API_BASE_URL=http://localhost:8080
```

#### Real iPhone (WiFi)
```env
API_BASE_URL=http://192.168.1.100:8080
# Ίδιο IP με Android
```

### 5.2 Βρες PC IP Address

```bash
# Windows
ipconfig
# Ψάξε: IPv4 Address: 192.168.X.X ή 10.0.X.X

# Mac
ifconfig
# Ψάξε: inet 192.168.X.X

# Linux
hostname -I
```

**Παράδειγμα**:
```
IPv4 Address: 192.168.1.45
```

Τότε χρησιμοποίησε:
```env
API_BASE_URL=http://192.168.1.45:8080
```

---

## ▶️ STEP 6: Εκτέλεση Android

### 6.1 Με Emulator

```bash
# Βεβαιώσου ότι emulator τρέχει
adb devices
# Expected: emulator-5554 device

# Εκτέλεση app
cd gymbro_app
flutter run

# Expected:
# Launching lib/main.dart on emulator-5554 in debug mode...
# [lots of build output]
# Flutter run key commands.
# r Hot reload. 🔥🔥🔥
# R Hot restart.
# h Repeat this help message.
# d Detach (terminate "flutter run").
# c Clear the screen
# q Quit (terminate the app for this session).
```

**Περίμενε**: 2-5 λεπτά για build

### 6.2 Με Πραγματικό Device

```bash
# Βεβαιώσου ότι device είναι συνδεδεμένο
adb devices
# Expected: XXXXX device

# Εκτέλεση
cd gymbro_app
flutter run

# Και πάλι, περίμενε build...
```

### 6.3 Τι Θα Δεις Στο Screen

```
GymBro Login Screen
├─ Username field
├─ Password field
└─ Login button
```

---

## 🍎 STEP 7: Εκτέλεση iOS

**Σημειώσεις**: ΜΟΝΟ σε Mac

### 7.1 Με iOS Simulator

```bash
# Άνοιξε simulator
open -a Simulator

# Εκτέλεση app
cd gymbro_app
flutter run

# Expected: Η app θα εμφανιστεί στο simulator
```

### 7.2 Με Πραγματικό iPhone

```bash
# Σύνδεσε iPhone

# Βρες iPhone ID
xcrun xcode-select --print-path

# Εκτέλεση
cd gymbro_app
flutter run -d <DEVICE_ID>
# ή απλά
flutter run
# (θα σε ρωτήσει αν έχεις πολλά devices)
```

---

## 🧪 STEP 8: Δοκιμή Εφαρμογής

### 8.1 Δοκιμή Login

**Δοκιμή 1: Valid Credentials**
```
Username: john_doe
Password: StrongPass123!
Expected: Redirect to home page
```

**Δοκιμή 2: Invalid Credentials**
```
Username: wrong_user
Password: wrong_pass
Expected: Error message "Invalid credentials"
```

**Δοκιμή 3: SQL Injection (Should Fail)**
```
Username: admin' OR '1'='1'--
Password: anything
Expected: Error (injection blocked)
```

### 8.2 Δοκιμή Security Features

**Δοκιμή 4: Token Storage (Android)**
1. Login successfully
2. Κάνε logout
3. Login again
4. **Expected**: Login works (token saved securely)

**Δοκιμή 5: HTTPS Connection**
```
Open Developer Tools (Android):
adb logcat | grep API_BASE_URL
Expected: https:// or http:// (ανάλογα config)
```

**Δοκιμή 6: Session Security**
1. Login
2. Force quit app
3. Reopen app
4. **Expected**: Still logged in (session kept)

### 8.3 Δοκιμή UI

- [ ] Login form εμφανίζεται
- [ ] Username field δέχεται input
- [ ] Password field κρύβει input (*)
- [ ] Login button ανταποκρίνεται
- [ ] Error messages εμφανίζονται σωστά
- [ ] Loading indicator εμφανίζεται κατά τη σύνδεση

---

## 🐛 STEP 9: Debugging

### 9.1 Δες Logs (Android)

```bash
# Real-time logs
adb logcat

# Φίλτραρε για Flutter
adb logcat | grep flutter

# Φίλτραρε για errors
adb logcat | grep ERROR

# Σώσε σε file
adb logcat > logs.txt
```

### 9.2 Δες Logs (iOS)

```bash
# Στο Xcode
# Window → Devices and Simulators
# Πάτα το device
# Κάνε scroll κάτω για Console output

# ή terminal
log stream --predicate 'process == "Runner"'
```

### 9.3 Hot Reload

Ενώ τρέχει `flutter run`:

```bash
# Σώσε κάτι στο code (π.χ. αλλάξε χρώμα)
# Στο terminal πάτα: r

# Περίμενε 1-2 δευτερόλεπτα
# Η εφαρμογή θα ανανεωθεί

# Για Hot Restart (πλήρης restart):
# Πάτα: R
```

---

## 📊 STEP 10: Test Matrix

### Δοκιμές που Πρέπει να Περάσουν

| Test | Android Emulator | Android Device | iOS Simulator | iPhone | Status |
|------|-----------------|-----------------|---------------|---------|--------|
| Login | ✓ | ✓ | ✓ | ✓ | 🟡 To Test |
| Signup | ✓ | ✓ | ✓ | ✓ | 🟡 To Test |
| SQL Injection Blocked | ✓ | ✓ | ✓ | ✓ | 🟡 To Test |
| Secure Storage | N/A | ✓ | N/A | ✓ | 🟡 To Test |
| HTTPS/HTTP Connection | ✓ | ✓ | ✓ | ✓ | 🟡 To Test |
| Error Messages | ✓ | ✓ | ✓ | ✓ | 🟡 To Test |
| UI Responsive | ✓ | ✓ | ✓ | ✓ | 🟡 To Test |

---

## ⚠️ STEP 11: Troubleshooting

### Problem: "flutter: command not found"
```bash
# Solution: Add Flutter to PATH
# Windows: Add C:\path\to\flutter\bin to PATH
# Mac/Linux: export PATH="$PATH:~/flutter/bin"
```

### Problem: "Emulator not found"
```bash
# Solution: Start emulator first
emulator -avd GymBro_Test
# or use Android Studio Device Manager
```

### Problem: "Connection refused" (Can't reach backend)
```bash
# Solution 1: Backend not running
# Start backend: java -jar target/demo-0.0.1-SNAPSHOT.jar

# Solution 2: Wrong IP address
# Check your .env file - use correct IP

# Solution 3: Firewall blocking
# Windows: Check Windows Defender Firewall
# Allow port 8080/8443 through firewall
```

### Problem: "Certificate error" (HTTPS)
```bash
# Solution: Use HTTP for development
# In .env: API_BASE_URL=http://...
# (Not https://... yet)
```

### Problem: "App crashes on login"
```bash
# Check logs:
adb logcat | grep ERROR
# or in Xcode console

# Common causes:
# 1. Backend not running
# 2. Wrong API URL in .env
# 3. Database not accessible
```

### Problem: "Device not recognized"
```bash
# Android:
adb kill-server
adb start-server
adb devices

# iOS:
xcrun xcode-select --reset
# Reconnect device
```

---

## 📋 STEP 12: Complete Testing Checklist

### Pre-Testing
- [ ] Flutter installed (`flutter --version`)
- [ ] Dependencies downloaded (`flutter pub get`)
- [ ] Backend running (`java -jar ...`)
- [ ] Backend accessible (`curl http://localhost:8080`)
- [ ] .env file created with correct URL
- [ ] Device/emulator ready

### Android Testing
- [ ] Android emulator started OR device connected
- [ ] `adb devices` shows device
- [ ] `flutter run` succeeds
- [ ] Login screen appears
- [ ] Login works with valid credentials
- [ ] Error appears with invalid credentials
- [ ] SQL injection blocked
- [ ] Logout works

### iOS Testing (Mac only)
- [ ] iOS simulator opened OR iPhone connected
- [ ] `flutter run` succeeds
- [ ] Login screen appears
- [ ] Login works with valid credentials
- [ ] Error appears with invalid credentials
- [ ] SQL injection blocked
- [ ] Logout works

### Security Testing
- [ ] Tokens stored securely (Android)
- [ ] HTTPS/HTTP connection works
- [ ] Session persists after app restart
- [ ] Password field masks input
- [ ] No sensitive data in logs

---

## 🎯 Quick Start Commands

### Android (Emulator)
```bash
# Terminal 1: Start Backend
cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro
java -jar target/demo-0.0.1-SNAPSHOT.jar

# Terminal 2: Start Emulator (if not running)
emulator -avd GymBro_Test

# Terminal 3: Run Flutter App
cd C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app
flutter run
```

### Android (Real Device)
```bash
# Terminal 1: Ensure device connected
adb devices

# Terminal 2: Backend running
cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro
java -jar target/demo-0.0.1-SNAPSHOT.jar

# Terminal 3: Run app
cd C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app
flutter run
```

### iOS (Mac - Simulator)
```bash
# Terminal 1: Start Backend
cd ~/path/to/GymBro/GymBro
java -jar target/demo-0.0.1-SNAPSHOT.jar

# Terminal 2: Start Simulator
open -a Simulator

# Terminal 3: Run Flutter
cd ~/path/to/GymBro/gymbro_app
flutter run
```

### iOS (Mac - Real Device)
```bash
# Terminal 1: Backend
cd ~/path/to/GymBro/GymBro
java -jar target/demo-0.0.1-SNAPSHOT.jar

# Terminal 2: App (will detect iPhone)
cd ~/path/to/GymBro/gymbro_app
flutter run
```

---

## 📸 Expected Screen Shots

### Initial Login Screen
```
┌─────────────────────┐
│  🏋️ GymBro         │
│                     │
│  Username           │
│  ┌─────────────────┐│
│  │ [_____________]││
│  └─────────────────┘│
│                     │
│  Password           │
│  ┌─────────────────┐│
│  │ [***********]  ││
│  └─────────────────┘│
│                     │
│  ┌─────────────────┐│
│  │  LOGIN          ││
│  └─────────────────┘│
│                     │
│  Don't have account?│
│  SIGN UP            │
└─────────────────────┘
```

### After Successful Login
```
┌─────────────────────┐
│  Welcome John! 👋   │
│  Athlete            │
│                     │
│  ┌──────────────┐   │
│  │ View Rooms   │   │
│  └──────────────┘   │
│                     │
│  ┌──────────────┐   │
│  │ My Profile   │   │
│  └──────────────┘   │
│                     │
│  ┌──────────────┐   │
│  │ Reservations │   │
│  └──────────────┘   │
│                     │
│  ┌──────────────┐   │
│  │ LOGOUT       │   │
│  └──────────────┘   │
└─────────────────────┘
```

---

## 🎓 Tips & Tricks

### 🚀 Fast Development
- Use hot reload (`r`) instead of full rebuild
- Keep terminal logs open to debug
- Test on both platforms regularly

### 📱 Real Device vs Emulator
- **Emulator**: Faster to start, good for initial testing
- **Real Device**: More realistic, catches OS-specific bugs

### 🔍 Debugging Tips
- Always check logs first (`adb logcat`)
- Use breakpoints in code (`debugger()`)
- Check backend logs for API errors
- Test both success and error cases

### 🛡️ Security Testing
- Try SQL injection in login
- Try XSS payloads (e.g., `<script>alert('xss')</script>`)
- Force quit and reopen to test session
- Check secure storage on real device

---

## ✅ Final Checklist

Before declaring "Ready for Testing":

- [ ] Backend builds without errors
- [ ] Backend starts successfully
- [ ] Mobile app builds (both Android & iOS)
- [ ] Can login with valid credentials
- [ ] Invalid credentials show error
- [ ] SQL injection is blocked
- [ ] App is responsive
- [ ] No crashes on normal usage
- [ ] Logs are clean (no errors)
- [ ] Security features work

---

## 📞 Support

### If Something Goes Wrong

1. **Check backend logs**: Look for errors
2. **Check mobile logs**: `adb logcat` or Xcode console
3. **Check network**: Can backend be reached?
4. **Check .env**: Is API_BASE_URL correct?
5. **Rebuild**: `flutter clean && flutter pub get && flutter run`

### Common Error Codes

| Error | Cause | Fix |
|-------|-------|-----|
| Connection refused | Backend not running | Start Java backend |
| 400 Bad Request | Invalid credentials | Use correct username/password |
| 403 Forbidden | Authentication failed | Check credentials |
| 500 Server Error | Backend error | Check backend logs |
| Network error | Can't reach backend | Check IP in .env |

---

## 🎉 Success!

Όταν όλα δουλεύουν:
- ✅ Login works
- ✅ App is responsive
- ✅ No errors in logs
- ✅ Security features active

**Congratulations! Mobile testing is complete!** 🚀

---

**Last Updated**: October 19, 2026  
**Status**: Ready for Mobile Testing  
**Supported Platforms**: iOS + Android  
**Estimated Testing Time**: 2-4 hours
