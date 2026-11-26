# 📱 GymBro Mobile - Quick Start (TLDR Version)

**Γρήγορη σύνοψη για iOS & Android testing**

---

## 🚀 Σε 5 Λεπτά

### 1️⃣ Άνοιξε 3 Terminals

```bash
# Terminal 1: Backend (EASY - Just double-click!)
# Δοπλό κλίκ: BUILD_AND_RUN.bat
# Ή manually:
cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro
mvnw.cmd clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar
# Περίμενε: "Started..."
```

```bash
# Terminal 2: Emulator/Device
# Android: emulator -avd GymBro_Test
# iOS: open -a Simulator
# Real device: Connect with USB
```

```bash
# Terminal 3: Flutter App
cd C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app
flutter pub get
flutter run
# Περίμενε: App εμφανίζεται
```

### 2️⃣ Δοκίμασε Login

```
Username: john_doe
Password: StrongPass123!
```

**Περίμενε**: Redirect to home page ✅

---

## 📱 Android Testing

### Android Emulator (Εύκολο - Recommend)

**Βήμα 1: Δημιούργησε Emulator**
```
Android Studio → Device Manager → Create Device
- Device: Pixel 5
- API Level: 30+
- Click Finish
```

**Βήμα 2: Ξεκίνησε**
```bash
emulator -avd GymBro_Test
# Περίμενε 1 λεπτό...
```

**Βήμα 3: Configure URL**
```bash
# Windows/Android Emulator uses this IP
# Edit gymbro_app\.env
API_BASE_URL=http://10.0.2.2:8080
```

**Βήμα 4: Run**
```bash
cd gymbro_app
flutter run
# Περίμενε 2-5 λεπτά (first time)
```

**Βήμα 5: Login**
```
Username: john_doe
Password: StrongPass123!
```

### Android Real Device

**Βήμα 1: Setup Device**
- Settings → About Phone → Tap Build Number 7x
- Settings → Developer Options → Enable USB Debugging
- Connect with USB cable

**Βήμα 2: Έλεγχος**
```bash
adb devices
# Expected: XXXXX device
```

**Βήμα 3: Configure URL**
```bash
# Βρες PC IP:
ipconfig
# IPv4 Address: 192.168.X.X

# Edit gymbro_app\.env
API_BASE_URL=http://192.168.X.X:8080
```

**Βήμα 4: Run**
```bash
cd gymbro_app
flutter run
```

---

## 🍎 iOS Testing (ΜΟΝΟ Mac)

### iOS Simulator

**Βήμα 1: Ξεκίνησε Simulator**
```bash
open -a Simulator
# ή: xcrun simctl boot "iPhone 14"
```

**Βήμα 2: Configure URL**
```bash
# iOS Simulator uses localhost
# Edit gymbro_app\.env
API_BASE_URL=http://localhost:8080
```

**Βήμα 3: Run**
```bash
cd gymbro_app
flutter run
```

### Real iPhone

**Βήμα 1: Setup iPhone**
- Settings → Privacy & Security → Developer Mode (iOS 16+)
- Enable toggle
- Restart phone

**Βήμα 2: Connect**
- USB cable to Mac
- Trust on iPhone

**Βήμα 3: Configure URL**
```bash
# Find Mac IP:
ifconfig | grep "inet "
# inet 192.168.X.X

# Edit gymbro_app\.env
API_BASE_URL=http://192.168.X.X:8080
```

**Βήμα 4: Run**
```bash
cd gymbro_app
flutter run
```

---

## ✅ Testing Checklist

- [ ] Backend running (`java -jar ...` shows "Started")
- [ ] Device/Emulator running
- [ ] `.env` file configured with correct IP
- [ ] `flutter pub get` ran successfully
- [ ] `flutter run` completed (app appears on screen)
- [ ] Login screen visible
- [ ] Can login with `john_doe` / `StrongPass123!`
- [ ] Redirects to home page after login
- [ ] Invalid credentials show error

---

## 🔧 Βρες PC IP Address

### Windows
```bash
ipconfig

# Ψάξε: IPv4 Address: 192.168.X.X
# Use: http://192.168.X.X:8080
```

### Mac
```bash
ifconfig

# Ψάξε: inet 192.168.X.X
# Use: http://192.168.X.X:8080
```

---

## 🐛 Quick Troubleshooting

### "Connection refused"
→ Backend not running, start: `java -jar target/demo-0.0.1-SNAPSHOT.jar`

### "Cannot reach server"
→ Wrong IP in .env, use `ipconfig` to find correct PC IP

### "flutter: command not found"
→ Flutter not in PATH, add to system PATH or use full path

### "Device not found"
→ Emulator not running OR device not connected

### "App crashes on login"
→ Check backend logs, likely wrong credentials or database not accessible

---

## 📋 Test Credentials

### Valid User
```
Username: john_doe
Password: StrongPass123!
Role: ATHLETE
```

### Test SQL Injection (Should be blocked)
```
Username: admin' OR '1'='1'--
Password: anything
Expected: Error message
```

### Test Invalid Login
```
Username: wrong
Password: wrong
Expected: "Invalid credentials" error
```

---

## 💡 Pro Tips

- Use **hot reload** while developing: Press `r` after code changes
- Check **logs**: `adb logcat | grep flutter` for Android
- **Kill backend**: `Ctrl+C` then restart if something wrong
- **Clean build**: `flutter clean && flutter pub get && flutter run`
- **Test on real device**: Catches OS-specific bugs

---

## ⏱️ Timeline

- **Setup**: 10-15 minutes
- **First build**: 5-10 minutes
- **Basic testing**: 15-20 minutes
- **Total**: ~30-45 minutes

---

## 🎯 Next Steps

1. ✅ Follow steps above for your platform
2. ✅ Test login works
3. ✅ Check for errors in logs
4. ✅ Read full guide (MOBILE_TESTING_GUIDE.md) for advanced testing
5. ✅ Run security tests from SECURITY_TESTING_RESULTS.md

---

## 📞 Need Help?

- Full guide: `MOBILE_TESTING_GUIDE.md`
- Security tests: `SECURITY_TESTING_RESULTS.md`
- Backend setup: `HTTPS_SETUP_GUIDE.md`

---

**Ready? Let's go! 🚀**
