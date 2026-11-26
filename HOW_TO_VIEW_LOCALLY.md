# 💻 Πώς Να Δεις Τη Σελίδα Τοπικά Στο Laptop

**Εύκολοι τρόποι για desktop testing**

---

## 🌐 OPTION 1: Browser (Easiest - Recommended)

### Βήμα 1: Ξεκίνησε Backend
```
Double-click: BUILD_AND_RUN.bat

ή manually:
cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro
mvnw.cmd clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

**Περίμενε**: "Started..." στο console

### Βήμα 2: Άνοιξε Browser
```
Chrome / Firefox / Edge → Πήγαινε σε:

http://localhost:8080/

ή

http://localhost:8080/login
```

### Βήμα 3: Δες Login Page
```
Θα δεις HTML form με:
- Username field
- Password field
- Login button
```

### Βήμα 4: Test Login
```
Username: john_doe
Password: StrongPass123!

Click Login

Αν όλα καλά: Θα ανακατευθυνθείς
```

---

## 🔍 Τι Θα Δεις

### Login Page
```
┌────────────────────────────────┐
│                                │
│         GymBro Login           │
│                                │
│  Username:                     │
│  [________________]            │
│                                │
│  Password:                     │
│  [________________]            │
│                                │
│  [  LOGIN BUTTON  ]            │
│                                │
│  Don't have account?           │
│  [ SIGN UP ]                   │
│                                │
└────────────────────────────────┘
```

### Successful Login
```
After login you'll see:
- Dashboard / Home Page
- Profile information
- Available rooms
- Reservations
- Logout button
```

---

## 🛠️ Full Step-By-Step

### Step 1: Backend Start

**Option A (Automatic - Easiest):**
```
1. Open File Explorer
2. Navigate to: C:\Users\ichlopts\IdeaProjects\GymBro\
3. Double-click: BUILD_AND_RUN.bat
4. Wait for: "Started [application] in X seconds"
5. Keep this window open!
```

**Option B (Manual):**
```
1. Open PowerShell
2. Copy & paste:
   cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro
   mvnw.cmd clean package
   java -jar target/demo-0.0.1-SNAPSHOT.jar

3. Wait for: "Started..."
```

### Step 2: Open Browser

```
1. Open: Chrome / Firefox / Edge
2. Type in address bar: http://localhost:8080/
3. Press Enter

You should see the login page!
```

### Step 3: Test Credentials

**Valid Login:**
```
Username: john_doe
Password: StrongPass123!

Click: LOGIN
```

**Invalid Login (to test error):**
```
Username: wrong
Password: wrong

Click: LOGIN
You should see error message
```

### Step 4: Explore

After successful login, you can:
- ✅ View rooms
- ✅ Make reservations
- ✅ View profile
- ✅ Logout

---

## 🐛 Troubleshooting

### "Cannot connect to localhost"
```
CAUSE: Backend not running
FIX: Make sure BUILD_AND_RUN.bat is running
    Or manually: java -jar target/demo-0.0.1-SNAPSHOT.jar

CHECK: You should see "Started..." in console
```

### "Connection refused"
```
CAUSE: Backend not started yet
FIX: Wait 30 seconds after running BUILD_AND_RUN.bat
    Check if "Started" message appears
```

### "Port 8080 already in use"
```
CAUSE: Another app using port 8080
FIX: 
  1. Close other backends/apps
  2. Or use different port:
     Edit application.properties:
     server.port=8081
     Then visit: http://localhost:8081/
```

### "Page shows error 404"
```
CAUSE: Wrong URL
FIX: Use exactly: http://localhost:8080/
    Not: http://localhost:8080/home
```

### "Blank white page"
```
CAUSE: Backend running but slow
FIX: Wait 5-10 seconds
    Refresh page (Ctrl+R or Cmd+R)
```

### "Can't login with john_doe"
```
CAUSE: Database doesn't have user
FIX: Check database is running
    Or signup with new user first
```

---

## 📊 Browser URLs

| Page | URL |
|------|-----|
| Login | http://localhost:8080/login |
| Signup | http://localhost:8080/signup |
| Home | http://localhost:8080/ |
| Rooms | http://localhost:8080/rooms |
| About | http://localhost:8080/about |

---

## 🖥️ Developer Tools (Optional)

### View Network Traffic
```
1. Open Browser
2. Press: F12 (or Cmd+Option+I on Mac)
3. Click: Network tab
4. Refresh page
5. See all HTTP requests

You can see:
- API calls to backend
- Response codes (200, 401, 429, etc.)
- Request/response data
- Headers (CSRF tokens, etc.)
```

### View Console Logs
```
1. F12 (Developer Tools)
2. Click: Console tab
3. Look for:
   - Error messages
   - API call logs
   - JavaScript errors
```

### Test Security Features
```
1. F12 → Network tab
2. Try SQL injection in username:
   admin' OR '1'='1'--
3. Should see error or blocked

4. Try XSS payload:
   <script>alert('xss')</script>
3. Should be escaped or blocked
```

---

## ✅ Quick Checklist

- [ ] BUILD_AND_RUN.bat running (or java -jar...)
- [ ] Console shows "Started..."
- [ ] Browser opens http://localhost:8080/
- [ ] Login page visible
- [ ] Can type username/password
- [ ] Login button works
- [ ] Invalid credentials show error
- [ ] Valid credentials (john_doe) login works
- [ ] Redirects to home page

---

## 📸 Screenshots You Should See

### Initial Load
```
Browser Address: http://localhost:8080/

Page displays:
- GymBro logo/title
- Login form
- Username input
- Password input
- Login button
- Sign up link
```

### After Valid Login
```
Page shows:
- User's name
- Dashboard with options
- Rooms list
- Reservations
- Logout button
```

### After Invalid Login
```
Error message appears:
- "Invalid credentials"
- "Please try again"
- Still on login page
```

---

## 🎯 For Different Testing

### Test SQL Injection Prevention
```
1. Open http://localhost:8080/login
2. In username field, type:
   admin' OR '1'='1'--

3. Click login
4. Should show error (injection blocked) ✅
```

### Test Rate Limiting
```
1. Open http://localhost:8080/login
2. Try logging in with wrong password
3. Try 5+ times rapidly
4. After 5 attempts, should get:
   "Too many requests" (429 error) ✅
```

### Test Security Headers
```
1. F12 → Network tab
2. Click on any request
3. Click: Response Headers tab
4. Look for:
   - X-Frame-Options: DENY ✅
   - X-Content-Type-Options: nosniff ✅
   - Content-Security-Policy ✅
```

### Test CSRF Protection
```
F12 → Network tab → Form submission
Look for:
- _csrf token in request
- Cookie header with XSRF-TOKEN

If present: CSRF protection working ✅
```

---

## 💡 Tips

### Refresh Page
- **Windows**: Ctrl + R
- **Mac**: Cmd + R
- **Hard Refresh** (clear cache):
  - **Windows**: Ctrl + Shift + R
  - **Mac**: Cmd + Shift + R

### Keep Backend Running
- Leave BUILD_AND_RUN.bat or terminal window open
- Don't close or minimize it
- Backend stops when you close window

### Test Multiple Times
- Try login multiple times
- Logout and login again
- Try different browsers
- Test on different devices (next)

### Multiple Terminals
```
Terminal 1: Backend (BUILD_AND_RUN.bat or java -jar)
Terminal 2: (Optional) For other commands

Keep Terminal 1 running!
```

---

## 🚀 Next: Mobile Testing

After testing locally in browser:

1. ✅ Configure .env with correct IP
2. ✅ Start Android emulator/device
3. ✅ Run: flutter run
4. ✅ Test login on mobile

See: START_HERE_MOBILE_TESTING.md

---

## 📞 Common Questions

### Q: How long until login page appears?
A: Usually 5-10 seconds from starting backend

### Q: Can I test without database?
A: No, database required. Make sure MySQL is running

### Q: Can I change port 8080?
A: Yes, edit application.properties:
   server.port=8081
   Then use: http://localhost:8081/

### Q: What if I see blank page?
A: 
1. Wait 10 seconds
2. Refresh (Ctrl+R)
3. Check console for errors (F12)
4. Restart backend

### Q: Can I test in multiple browsers?
A: Yes! Use Chrome, Firefox, Safari, Edge - all work

---

## ✨ Success Indicators

When everything works you'll see:

✅ Backend console: "Started..."  
✅ Browser: Login page loads  
✅ Can enter username/password  
✅ Invalid login shows error  
✅ Valid login redirects to home  
✅ F12 shows 200 OK responses  
✅ No errors in console  

---

**Ready? Start with:**

1. Double-click BUILD_AND_RUN.bat
2. Wait for "Started..."
3. Open http://localhost:8080/
4. See login page! 🎉

---

## Τι Έκανες Σήμερα

✅ Έχεις ολοκληρωμένη εφαρμογή  
✅ Με 8 security fixes  
✅ Έτοιμη για testing  
✅ Τόσο locally όσο και σε mobile  

**Συγχαρητήρια! 🚀**
