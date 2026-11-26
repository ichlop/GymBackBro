# 🔧 Debug - Γιατί Δεν Ανοίγει Η Σελίδα

**Βήμα-προς-βήμα troubleshooting**

---

## ⚠️ ΣΥΝΗΘΗΣ ΠΡΟΒΛΗΜΑ: "Η Σελίδα Δεν Ανοίγει"

### Πιθανές Αιτίες:

1. ❌ Backend δεν ξεκίνησε σωστά
2. ❌ Backend ακόμα φορτώνεται
3. ❌ Backend crashed
4. ❌ Λάθος URL
5. ❌ Port 8080 χρησιμοποιείται από άλλη app
6. ❌ Database δεν είναι accessible
7. ❌ Firewall blocking

---

## 🔍 ΒΗΜΑ 1: Ελέγχου Αν Backend Τρέχει

### Ανοίξε PowerShell ΚΑΙ δοκίμασε:

```powershell
# Έλεγχος αν port 8080 ακούει
netstat -ano | findstr :8080
```

### Αποτέλεσμα Αν Δουλεύει:
```
TCP    127.0.0.1:8080         0.0.0.0:0              LISTENING       XXXX
TCP    [::1]:8080             [::]:0                 LISTENING       XXXX
```

### Αποτέλεσμα Αν ΔΕ Δουλεύει:
```
(no results)
```

---

## 🚀 ΒΗΜΑ 2: Σταμάτησε Τα Παλιά Processes

Αν υπάρχουν παλιά processes:

```powershell
# Βρες process ID από παραπάνω (το XXXX)
# π.χ. 12345

# Σταμάτησε το
taskkill /PID 12345 /F
```

---

## 💾 ΒΗΜΑ 3: Ξεκίνησε Backend Σωστά

### OPTION A: Automatic (Recommended)

```
1. Open File Explorer
2. Go to: C:\Users\ichlopts\IdeaProjects\GymBro\
3. Right-click: START_BACKEND_SIMPLE.bat
4. Click: "Run as Administrator"
5. A window opens - KEEP IT OPEN!
```

### OPTION B: Manual

```powershell
# Ανοίξε PowerShell ΚΑΙ εκτέλεσε:

cd "C:\Users\ichlopts\IdeaProjects\GymBro\GymBro"

java -jar target/demo-0.0.1-SNAPSHOT.jar
```

### Τι Θα Δεις:
```
[lots of startup messages]
...
Started DemoApplication in 15.234 seconds
```

**ΣΗΜΑΝΤΙΚΟ**: Περίμενε ΠΟΛ Υ για αυτό το μήνυμα!

---

## ⏱️ ΒΗΜΑ 4: Περίμενε Αρκετά

Αφού ξεκινήσει το backend:

```
1. Wait 30-60 seconds (πολλή αναμονή!)
2. Ο backend φορτώνει τη βάση δεδομένων
3. Ενεργοποιεί όλα τα filters
4. ΤΟΤΕ είναι έτοιμο για requests
```

---

## 🌐 ΒΗΜΑ 5: Ανοίξε Browser Σωστά

```
1. Open: Chrome / Firefox / Edge
2. In address bar type ΑΚΡΙΒΩΣ:
   
   http://localhost:8080/
   
   (Όχι: localhost:8080 - χρειάζεται το http://)
   (Όχι: http://127.0.0.1:8080 - θα δοκιμάσουμε αργότερα)

3. Press ENTER
```

### Τι Θα Δεις:

**Αν δουλεύει:**
```
Login page with:
- GymBro title
- Username field
- Password field
- Login button
```

**Αν δεν δουλεύει:**
```
"This site can't be reached"
ή
"Connection refused"
```

---

## 🐛 ΒΗΜΑ 6: Αν Ακόμα Δεν Δουλεύει

### Δοκίμασε Αυτά:

**A. Hard Refresh Browser**
```
Windows: Ctrl + Shift + R
Mac:     Cmd + Shift + R
```

**B. Δοκίμασε Άλλο Browser**
```
Chrome → Firefox → Edge
```

**C. Δοκίμασε Alternative URL**
```
http://127.0.0.1:8080/
(ίδιο με localhost, απλά IP address)
```

**D. Έλεγχος Console Output**

Στο PowerShell window όπου τρέχει το backend, ψάξε για:

```
❌ Error messages
❌ Exceptions
❌ "Unable to connect to database"
❌ "Port already in use"
```

---

## 🔍 ΒΗΜΑ 7: Ελέγχου Database

### Έλεγχος Αν MySQL Τρέχει

```powershell
# Δοκίμασε να συνδεθείς:
mysql -u root -p

# Θα σε ρωτήσει password
# Type: root
# Press Enter

# Αν δουλεύει, δες:
show databases;
```

### Αν MySQL Δεν Τρέχει

```
Πρέπει να το ξεκινήσεις:

1. Services (Windows):
   - Search: "Services"
   - Find: "MySQL57" ή όμοιο
   - Double-click
   - Click "Start"

2. Ή manually:
   - Go to MySQL installation folder
   - Run: mysqld
```

---

## 📋 CHECKLIST - Τι Πρέπει Να Ισχύει

Όταν όλα δουλεύουν σωστά, έχεις:

- [ ] PowerShell/CMD window ανοιχτό με backend
- [ ] Backend console δείχνει "Started..."
- [ ] MySQL τρέχει (σύνδεση δουλεύει)
- [ ] Port 8080 δεν χρησιμοποιείται από άλλη app
- [ ] Browser πληκτρολογεί: http://localhost:8080/
- [ ] Login page εμφανίζεται

---

## 🎯 COMPLETE PROCEDURE - Από Την Αρχή

### Step 1: Σταμάτησε Παλιά
```powershell
# Kill παλιά processes
netstat -ano | findstr :8080
taskkill /PID [PID] /F
```

### Step 2: Ξεκίνησε MySQL
```powershell
# Ή through Services.msc
# Βεβαιώσου είναι running
```

### Step 3: Ξεκίνησε Backend
```powershell
cd "C:\Users\ichlopts\IdeaProjects\GymBro\GymBro"
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

**Περίμενε το:**
```
Started DemoApplication in X seconds
```

### Step 4: Άνοιξε Browser
```
Chrome/Firefox
http://localhost:8080/
Enter
```

### Step 5: Δες Login Page ✅

---

## 🔐 Test Αν Δουλεύει

Μετά που εμφανιστεί η login page:

**Try Valid Login:**
```
Username: john_doe
Password: StrongPass123!
Click: LOGIN
```

**Expected:** Redirect to dashboard

---

## 💾 ΑΠΟΘΗΚΕΥΣΗ ΔΙΑΔΙΚΑΣΙΑΣ

Αν ήταν μπερδεμένο, εδώ είναι πιο απλά:

```
1. Ξεκινήστε με ADMINISTRATOR rights
2. cd "C:\Users\ichlopts\IdeaProjects\GymBro\GymBro"
3. java -jar target/demo-0.0.1-SNAPSHOT.jar
4. Περίμενε 60 seconds (σημαντικό!)
5. Άνοιξε: http://localhost:8080/
6. Δες login page
7. Δοκίμασε: john_doe / StrongPass123!
```

---

## 🚨 COMMON ERRORS & FIXES

### Error: "Connection refused"
```
CAUSE: Backend not started or crashed
FIX: 
1. Check console for errors
2. Restart: java -jar target/demo-0.0.1-SNAPSHOT.jar
3. Wait 60 seconds
```

### Error: "This site can't be reached"
```
CAUSE: Backend not listening on 8080
FIX:
1. Check: netstat -ano | findstr :8080
2. If nothing: backend crashed
3. Restart it
```

### Error: "Port 8080 already in use"
```
CAUSE: Another app using 8080
FIX:
1. Find: netstat -ano | findstr :8080
2. Kill: taskkill /PID XXXX /F
3. Restart backend
```

### Error: "Database connection failed"
```
CAUSE: MySQL not running
FIX:
1. Check: MySQL is running
2. Verify: mysql -u root -p works
3. Check: application.properties has right connection

If MySQL crashed:
1. Services → MySQL → Start
2. Or: Search "Services" → Find MySQL → Start
```

### Error: "Cannot find java"
```
CAUSE: Java not in PATH
FIX:
1. Install Java 17+
2. Add to PATH environment variable
3. Or use full path:
   C:\Program Files\Java\jdk-17\bin\java.exe -jar ...
```

---

## 📞 IF STILL NOT WORKING

**Collect this info:**

1. Screenshot of error
2. Console output (copy-paste)
3. Result of: `netstat -ano | findstr :8080`
4. Result of: `java -version`
5. Result of: `mysql -u root -p` (can you connect?)

**Then check:**
- [ ] Backend window shows "Started"?
- [ ] MySQL running?
- [ ] Port 8080 in use?
- [ ] Firewall blocking?
- [ ] Java 17+?

---

## ✅ SUCCESS INDICATORS

You know it's working when:

✅ Backend PowerShell shows: "Started [application]"  
✅ Browser loads: http://localhost:8080/  
✅ Login form visible  
✅ Can type username/password  
✅ Login button clickable  
✅ F12 shows no red errors  

---

## 🎯 SIMPLIFIED STEPS

If you're lost, just do this:

```
1. Open PowerShell
2. cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro
3. java -jar target/demo-0.0.1-SNAPSHOT.jar
4. WAIT 60 SECONDS (very important!)
5. Open Chrome
6. Type: http://localhost:8080/
7. Press Enter
8. You should see login page
```

If you see login page → SUCCESS ✅

If you don't → Check MySQL is running

---

**Most common issue: NOT WAITING LONG ENOUGH!**

**The backend takes 30-60 seconds to fully start.**

Wait, then try again.

---

**Go back and try from ΒΗΜΑ 1!** 🚀
