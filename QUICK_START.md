# 🚀 Quick Start Guide - CMS Implementation

## 1️⃣ Rebuild Project
```
Double-click: REBUILD_FIXED.bat
```
Wait for: **"BUILD SUCCESSFUL!"**

---

## 2️⃣ Run Backend
```powershell
cd C:\Users\ichlopts\IdeaProjects\GymBro\GymBro
java -jar target/demo-0.0.1-SNAPSHOT.jar
```
Wait for: **"Started GymApplication"**

---

## 3️⃣ Access Admin Panel
```
http://localhost:8080/admin/dashboard
```

**Login:**
- Username: `admin`
- Password: `admin`

---

## 4️⃣ Admin Dashboard (6 Buttons)

### 1. Rooms
- Manage room schedules
- Add athletes to time slots
- View weekly schedule

### 2. Athletes
- Add/Delete athletes
- Manage user roles
- Update athlete information

### 3. About
- Edit About page content
- Simple text editor
- Auto-save with notification

### 4. Contact
- Edit phone number
- Edit email address
- Edit physical address
- Edit working hours

### 5. Rooms Content
- Manage carousel images for /rooms page
- Upload image files
- Set position, name, description
- Delete rooms
- Page refreshes after changes

### 6. Trainers
- Manage trainers for /trainers page
- Upload trainer images
- Set specialty and description
- Set display position
- Delete trainers
- Page refreshes after changes

---

## 5️⃣ Public Pages (Updated with Dynamic Data)

### /about
- Displays content from database
- Falls back to default if empty

### /rooms
- Carousel with database rooms
- Images from file uploads
- Falls back to default if empty

### /trainers
- Carousel with database trainers
- Images from file uploads
- Shows name, specialty, description
- Falls back to default if empty

### /contact
- Phone, address, email from database
- Working hours display
- Falls back to default if empty

---

## 📝 New Features Summary

✅ **About Page Editor** - Edit text content
✅ **Contact Info Manager** - Phone, Email, Address, Hours
✅ **Rooms Carousel Manager** - Upload images, manage carousel
✅ **Trainers Manager** - Upload images, manage trainers
✅ **Image Upload** - File upload with Base64 storage
✅ **Dynamic Pages** - All public pages use database content
✅ **Auto-Refresh** - Pages refresh after add/delete
✅ **Success Alerts** - Green alerts for all actions
✅ **Confirmation Modals** - Professional delete confirmations

---

## 🔧 Database Auto-Creation

When you first run the app:
- Hibernate creates all CMS tables automatically
- Default data is created on first access
- No manual database setup needed

---

## 🎯 Test Scenario

1. **Edit About:**
   - Go to Admin → About
   - Change text
   - Save
   - Visit /about to see changes

2. **Add Room to Carousel:**
   - Go to Admin → Rooms Content
   - Click "+ Add Room"
   - Fill form (name, description, position, upload image)
   - Save
   - Visit /rooms to see in carousel

3. **Add Trainer:**
   - Go to Admin → Trainers
   - Click "+ Add Trainer"
   - Fill form (name, specialty, description, position, upload image)
   - Save
   - Visit /trainers to see in carousel

4. **Update Contact:**
   - Go to Admin → Contact
   - Edit phone, email, address, hours
   - Save
   - Visit /contact to see changes

---

## ⚠️ Important Notes

- **Images:** Stored as Base64 in database (LONGBLOB field)
- **Position:** Controls order in carousels (1, 2, 3...)
- **Fallback:** Public pages show defaults if database is empty
- **Auto-Refresh:** After add/delete, page refreshes to show changes

---

## 📋 Files Created

### Models
- About.java
- Contact.java
- RoomContent.java
- Trainer.java

### Repositories
- AboutRepository.java
- ContactRepository.java
- RoomContentRepository.java
- TrainerRepository.java

### Admin Pages
- adminAbout.html
- adminContact.html
- adminRoomsContent.html
- adminTrainers.html

### Updated Pages
- admin/dashboard.html (6 buttons)
- about.html (dynamic)
- rooms.html (dynamic carousel)
- trainers.html (dynamic carousel)
- contact.html (dynamic)

### Updated Controllers
- AdminController.java (new endpoints)
- HomeController.java (dynamic data passing)

---

## 🚨 If Something Goes Wrong

1. **Check Rebuild:**
   ```
   Double-click REBUILD_FIXED.bat again
   ```

2. **Check Logs:**
   - Look at console output from java -jar command
   - Check for database connection errors

3. **Check Database:**
   - Make sure MySQL is running
   - Database name: mygym
   - Tables should be created automatically

4. **Clear Cache:**
   - Stop the app
   - Delete target folder
   - Rebuild

---

**Ready? Let's go! 🎉**
