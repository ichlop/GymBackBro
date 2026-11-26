# GymBro Application - Complete Testing Guide

## Fixes Applied
✅ **Circular Reference Fixed** - Room/Reservation entities now use @JsonIgnore
✅ **CSRF Tokens Added** - Dashboard now includes CSRF meta tags and form submission
✅ **Favicon 404 Removed** - Favicon requests now handled gracefully

---

## PART 1: ATHLETE USER FLOW

### Step 1: Signup as New Athlete
1. Go to http://localhost:8080/signup
2. Fill in the form:
   - Username: `testathlete`
   - Password: `Password123` (must contain uppercase, lowercase, number)
   - Role: Select **ATHLETE**
3. Click **Signup**
4. ✅ Expected: Redirected to login page

### Step 2: Login as Athlete
1. Go to http://localhost:8080/login
2. Enter credentials:
   - Username: `testathlete`
   - Password: `Password123`
3. Click **Login**
4. ✅ Expected: Redirected to /athlete/dashboard

### Step 3: View Dashboard
1. You should see:
   - Room selection dropdown
   - Date picker
   - Navigation bar with "Logout" button
   - "Reserve a Room" heading
2. ✅ Expected: No errors in browser console (F12)

### Step 4: Create Reservation
1. Select a room from dropdown (e.g., "Room 1")
2. Select a future date (tomorrow or later)
3. Click on an available time slot (green button, e.g., "06:00")
4. Time slot should turn yellow (selected)
5. Click **Reserve** button
6. ✅ Expected: 
   - Green success message appears
   - Form resets
   - NO 403 Forbidden error

### Step 5: Try to Create Duplicate Reservation
1. Try to reserve the same room, same date, same time
2. ✅ Expected: Error message "Room full for this time"

### Step 6: Create Second Reservation (Different Time)
1. Same room and date, but different time slot
2. Click **Reserve**
3. ✅ Expected: Success message

### Step 7: Delete Reservation as Athlete
1. Make a reservation first (if not already done)
2. Look for a "My Reservations" section or delete option on dashboard
3. Delete the reservation
4. ✅ Expected: Reservation deleted successfully (if feature implemented)

### Step 8: Logout
1. Click **Logout** button
2. ✅ Expected: Redirected to login page

---

## PART 2: ADMIN USER FLOW

### Step 1: Login as Admin
1. Go to http://localhost:8080/login
2. Enter credentials:
   - Username: `admin`
   - Password: `admin`
3. Click **Login**
4. ✅ Expected: Redirected to /admin/dashboard

### Step 2: View Admin Dashboard
1. You should see multiple buttons:
   - "Rooms Schedule"
   - "Athletes"
   - "About"
   - "Contact"
   - And other management options
2. ✅ Expected: Dashboard loads without errors

### Step 3: Manage Rooms
1. Click **"Rooms Schedule"** button
2. You should see:
   - Left side: List of existing rooms
   - Right side: Date picker and schedule table
   - "+ Add Room" button
3. Select a room from the left list
4. Select a date (today or future date)
5. ✅ Expected: Schedule table shows time slots with athlete names

### Step 4: View Athlete Reservations
1. In the schedule, you should see:
   - **Hour** column (time slots 06:00-21:00)
   - **Athletes** column (names of athletes who reserved)
   - **Actions** column (delete buttons)
2. ✅ Expected: The reservation you made as athlete is visible

### Step 5: Delete Reservation from Admin
1. Click the **X** or **Delete** button in the Actions column
2. ✅ Expected: 
   - Reservation deleted successfully
   - Schedule table updates immediately
   - No errors

### Step 6: Create Reservation from Admin
1. Click on the room's schedule
2. Look for "+ Add Athlete" or similar button
3. Search for and select the athlete (`testathlete`)
4. Select a time slot
5. Click **Add**
6. ✅ Expected: New reservation appears in the schedule

### Step 7: Delete the Admin-Created Reservation
1. Find the reservation you just created
2. Click delete
3. ✅ Expected: Deleted successfully

### Step 8: Test Room Management
1. Look for **"+ Add Room"** button
2. Try adding a new room (optional)
3. Try deleting a room by clicking X next to it
4. ✅ Expected: Operations work smoothly

### Step 9: Logout from Admin
1. Click **Logout**
2. ✅ Expected: Redirected to home page

---

## PART 3: BROWSER CONSOLE CHECKS

### Open Browser Developer Tools (F12)
Check the **Console** tab for errors:

**❌ ERRORS YOU SHOULD NOT SEE:**
- `Unhandled exception while processing request: NoResourceFoundException`
- `Document nesting depth (1001) exceeds the maximum allowed (1000)`
- `403 Forbidden` errors
- `CSRF token not found`
- Any RED error messages

**✅ WARNINGS YOU CAN IGNORE:**
- `favicon.ico 404` (if it still appears, it's now handled)
- CORS warnings (if development environment)

---

## PART 4: ADDITIONAL EDGE CASES

### Test 1: Multiple Concurrent Reservations
1. Try to reserve room multiple times in same timeslot (as athlete or admin)
2. ✅ Expected: Only capacity number of reservations allowed

### Test 2: Past Date Prevention
1. Try to select a past date in athlete dashboard
2. ✅ Expected: Date picker prevents selection

### Test 3: Invalid Time Slot
1. Try to manually manipulate URL to invalid times
2. ✅ Expected: Server returns error gracefully

### Test 4: Session Timeout
1. Login as athlete
2. Leave browser idle for 30 minutes
3. Try to create reservation
4. ✅ Expected: Redirected to login (session expired)

---

## SUMMARY CHECKLIST

### Must Pass (All marked ✅)
- [ ] Athlete signup works
- [ ] Athlete login works
- [ ] Athlete dashboard displays correctly
- [ ] Time slots load dynamically
- [ ] Reservation creation succeeds
- [ ] Capacity checking works (room full prevention)
- [ ] Athlete can delete reservation (if implemented)
- [ ] Admin login works
- [ ] Admin dashboard displays correctly
- [ ] Admin can view reservations by room/date
- [ ] Admin can delete reservations
- [ ] Admin can create reservations
- [ ] NO console errors
- [ ] NO 403 CSRF errors
- [ ] NO circular reference errors
- [ ] Logout works
- [ ] Session handling works

---

## TROUBLESHOOTING

### If you see 403 Forbidden error:
1. Check browser console (F12 → Console)
2. Check application logs
3. Ensure CSRF tokens are in page HTML: `<meta name="_csrf">` and `<meta name="_csrf_header">`
4. Verify SecurityConfig permits /athlete/reserve endpoint

### If you see circular reference error:
1. Check that @JsonIgnore is applied to:
   - `Room.reservations` field
   - `Reservation.user` field
2. Rebuild application: `./mvnw clean compile`
3. Clear browser cache (Ctrl+Shift+Delete)

### If reservations don't save:
1. Check database connection
2. Verify User entity has proper relationships
3. Check ReservationService.addReservation() logic
4. View application logs for SQL errors

---

**Date**: 2026-11-04
**Version**: 1.0
**Status**: Ready for testing
