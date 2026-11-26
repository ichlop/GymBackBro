# GymBro - Quick Start Guide

## 🚀 Run the Application

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

Application will start at: **http://localhost:8080**

---

## 👤 Test Credentials

### Admin Account
- **URL**: http://localhost:8080/login
- **Username**: `admin`
- **Password**: `admin`
- **Role**: ADMIN

### Create New Athlete Account
- **URL**: http://localhost:8080/signup
- **Username**: `testathlete` (any unique username)
- **Password**: `Password123` (must have uppercase, lowercase, digit)
- **Role**: ATHLETE

---

## 🎯 Quick Test Flow (5 minutes)

### 1. Signup as Athlete
```
http://localhost:8080/signup
→ Username: testathlete
→ Password: Password123
→ Role: ATHLETE
→ Click: Signup
```

### 2. Login as Athlete
```
http://localhost:8080/login
→ Username: testathlete
→ Password: Password123
→ Click: Login
```

### 3. Make a Reservation
```
Dashboard → Select Room → Select Date → Select Time → Click Reserve
→ Success message appears
```

### 4. Login as Admin
```
http://localhost:8080/logout
http://localhost:8080/login
→ Username: admin
→ Password: admin
→ Click: Login
```

### 5. View Reservations in Admin
```
Dashboard → "Rooms Schedule" → Select Room → Select Date
→ See athlete's reservation in schedule
```

### 6. Delete Reservation from Admin
```
Click X button next to athlete's name
→ Reservation deleted
```

---

## ✅ What Should Work

| Feature | Expected Result |
|---------|-----------------|
| Signup | New athlete account created ✅ |
| Login | User logged in and redirected ✅ |
| Dashboard | Rooms loaded with time slots ✅ |
| Reserve | No 403 error, success message ✅ |
| Admin Login | Admin dashboard loads ✅ |
| View Schedule | Reservations display correctly ✅ |
| Delete | Reservation removed ✅ |
| Logout | User logged out ✅ |

---

## ❌ What Should NOT Happen

❌ 403 Forbidden error  
❌ Document nesting depth exceeded  
❌ favicon.ico errors  
❌ CSRF token validation failure  
❌ Circular reference errors  
❌ Exception stack traces in browser  
❌ Red errors in console (F12)

---

## 🔍 Verify Fixes

### 1. Check Favicon Fix
- Open browser console (F12)
- Should NOT see favicon 404 error
- ✅ FIXED

### 2. Check CSRF Fix
- Create a reservation as athlete
- Should NOT see 403 error
- Success message should appear
- ✅ FIXED

### 3. Check Circular Reference Fix
- Check Admin Dashboard
- Should load without errors
- ✅ FIXED

---

## 📊 Key Endpoints

| Endpoint | Method | Role | Purpose |
|----------|--------|------|---------|
| `/` | GET | Public | Home page |
| `/signup` | GET/POST | Public | User registration |
| `/login` | GET/POST | Public | User login |
| `/athlete/dashboard` | GET | ATHLETE | Athlete home |
| `/athlete/reserve` | POST | ATHLETE | Create reservation |
| `/athlete/api/slots` | GET | ATHLETE | Get available times |
| `/admin/dashboard` | GET | ADMIN | Admin home |
| `/admin/rooms` | GET | ADMIN | Manage rooms |
| `/reservation/getByRoom` | GET | ADMIN | View schedule |
| `/reservation/delete` | DELETE | ADMIN | Delete reservation |

---

## 🔧 Troubleshooting

### Issue: Connection Refused
**Solution**: Check if app is running on port 8080
```bash
# Kill process on port 8080 (if needed)
# Windows: netstat -ano | findstr :8080
# Then: taskkill /PID <PID> /F
```

### Issue: Database Error
**Solution**: Check MySQL is running
```bash
# Windows: MySQL Service must be running
# Linux: sudo systemctl start mysql
# Mac: brew services start mysql
```

### Issue: 403 Forbidden on Reserve
**Solution**: See FIXES_APPLIED.md → Issue 3
- Clear browser cache (Ctrl+Shift+Delete)
- Refresh page
- Try again

### Issue: Console Errors
**Solution**: Check browser console (F12 → Console)
- Red errors indicate issues
- Yellow warnings can be ignored
- See PROJECT_STATUS.md for details

---

## 📚 Documentation Files

- **TESTING_GUIDE.md** - Complete step-by-step testing
- **FIXES_APPLIED.md** - Technical details of all fixes
- **PROJECT_STATUS.md** - Project overview and architecture

---

## ⏱️ Estimated Time to Test

| Task | Time |
|------|------|
| Signup | 1 min |
| Athlete Flow | 2 min |
| Admin Flow | 2 min |
| Verify Fixes | 1 min |
| **Total** | **~6 min** |

---

## 🎓 Next Steps

1. ✅ Run application
2. ✅ Follow Quick Test Flow above
3. ✅ Check for errors in console (F12)
4. ✅ See TESTING_GUIDE.md for advanced testing
5. ✅ Report any issues

---

## 🆘 Need Help?

1. Check **TESTING_GUIDE.md** → Troubleshooting section
2. Check **FIXES_APPLIED.md** → Technical details
3. Check **PROJECT_STATUS.md** → Architecture & features
4. View browser console (F12 → Console tab)
5. View application logs

---

**Ready to test?** Start here: http://localhost:8080/signup

🚀 Let's go! 🚀
