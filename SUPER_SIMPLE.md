# 🚀 SUPER SIMPLE - Τα Μόνο 4 Βήματα

---

## 1️⃣ Open PowerShell

```
Windows: Press "Windows Key" + "X"
Select: "Windows PowerShell" (or Terminal)
```

---

## 2️⃣ Type This EXACTLY:

```powershell
cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

**Press Enter**

---

## 3️⃣ WAIT 60 SECONDS

**YOU MUST WAIT!** The screen will show lots of text.

**Look for this message:**
```
Started DemoApplication in X.XXX seconds
```

When you see this → Backend is ready!

---

## 4️⃣ Open Browser & Go To:

```
http://localhost:8080/
```

**That's it!**

You should see the login page! 🎉

---

## ✅ You're Done If You See:

- Login form with:
  - Username field
  - Password field
  - Login button

---

## 🔑 Test It:

```
Username: john_doe
Password: StrongPass123!
Click: LOGIN
```

---

## ❌ If It Doesn't Work:

### Most Common: "Can't connect"
**Solution:** You didn't wait long enough!
- Go back to Step 3
- Wait 60+ seconds
- Try browser again

### Error: "Port 8080 already in use"
**Solution:** Another app using it
```powershell
# Kill it:
netstat -ano | findstr :8080
taskkill /PID XXXX /F

# Then start again from Step 2
```

### Error: "Cannot find java"
**Solution:** Java not installed or not in PATH
- Install Java 17+
- Then try again

### Error: "Database connection failed"
**Solution:** MySQL not running
- Start MySQL service
- Then restart backend

---

## 📋 Checklist:

- [ ] Opened PowerShell
- [ ] Typed command in Step 2
- [ ] Waited 60 seconds
- [ ] See "Started [application]" message
- [ ] Opened browser
- [ ] Typed: http://localhost:8080/
- [ ] See login page

---

## 🎯 If Everything Above Checked:

**You're done! Backend is working!** ✅

Try login with:
- Username: john_doe
- Password: StrongPass123!

---

**Still confused? Check: DEBUG_WHY_NOT_WORKING.md**

**Otherwise: You're done! Enjoy!** 🎉
