# Debug Memberships Issue

## Problem
When assigning two different types of memberships (e.g., Pilates 1 month + Group Personal 3 months), only the first one is displayed.

## Quick Test (5 minutes)

### Step 1: Restart the application
```bash
# Rebuild and restart
mvn clean package
java -jar target/gymbro.jar
```

### Step 2: Open test page
Navigate to: **http://localhost:8080/api/memberships/test**

You'll see a debug interface with two buttons.

### Step 3: Assign memberships manually

1. Go to Athlete Management
2. Click "💳 Assign" on an athlete (e.g., ID = 1)
3. Select "Pilates", Duration: 1 Month, Click "Assign Selected"
4. Wait for success message
5. Click "💳 Assign" again
6. Select "Group Personal", Duration: 3 Months, Click "Assign Selected"
7. Wait for success message

### Step 4: Test the debug page

1. Return to test page: http://localhost:8080/api/memberships/test
2. Enter the Athlete ID (e.g., 1)
3. Click "Test Both"
4. Compare results:

```
Regular Endpoint Result:
  If shows 1 membership: ❌ PROBLEM
  If shows 2 memberships: ✅ OK

Debug Endpoint Result:
  Should always show 2 memberships
```

## Expected Results

**After Assignment Flow Above:**

| Endpoint | Should Show | Count |
|----------|-----------|-------|
| Regular `/api/memberships/user/1` | Active only | 2 |
| Debug `/api/memberships/user/1/debug` | All in DB | 2 |

### ✓ If both show 2: Problem is FIXED!
### ✗ If regular shows 1, debug shows 2: Problem exists in query

## What Changed in Code

### 1. Repository
Added new query method:
```java
@Query("SELECT m FROM Membership m WHERE m.user = :user AND m.status = 'ACTIVE' AND m.endDate >= CURRENT_DATE")
List<Membership> findAllActiveMemberships(User user);
```

### 2. Service
Updated to use new query:
```java
public List<Membership> getMembershipsForUser(User user) {
    return membershipRepository.findAllActiveMemberships(user);
}
```

### 3. Endpoints
- `/api/memberships/test` → Debug test page
- `/api/memberships/user/{id}` → Regular endpoint (updated with logging)
- `/api/memberships/user/{id}/debug` → Debug endpoint (shows all memberships)

### 4. Logging
All operations now log with 🔍, 🔧, etc. for easy identification in console logs.

## Server Logs to Check

Open terminal where app is running and look for:

```
🔍🔍🔍 Retrieved 2 ACTIVE memberships for user: giannis (id=1)
🔧🔧🔧   [1] Pilates | Status: ACTIVE | Dates: 2025-01-01 → 2025-02-01 | Pilates: 8 | Group: null
🔧🔧🔧   [2] Group Personal | Status: ACTIVE | Dates: 2025-01-01 → 2025-04-01 | Pilates: null | Group: 4
```

If you see this, the database has both memberships and the system retrieved them correctly.

## Browser Console

Open F12 → Console and look for:

```
Assigning package 1/2: packageId=1
✓ Package 1/2 assigned successfully
Assigning package 2/2: packageId=2
✓ Package 2/2 assigned successfully
All assignments complete. Refreshing data...
```

## Still Not Working?

### Check these:

1. **Database directly:**
   ```bash
   # On server/laptop
   mysql -uroot -p mygym
   SELECT id, user_id, package_id, status, start_date, end_date FROM memberships WHERE user_id = 1;
   ```
   Should show 2 rows with different package_ids

2. **Check logs:**
   - Search for 🔍🔍🔍 in server logs
   - Should say "Found 2 ACTIVE memberships"

3. **Check browser logs:**
   - F12 → Console
   - Should show no errors
   - Should see "Update successful" messages

4. **Clear cache:**
   ```javascript
   // In browser console
   localStorage.clear()
   location.reload()
   ```

## Files Modified

- `src/main/java/com/example/repository/MembershipRepository.java` - Added query
- `src/main/java/com/example/service/MembershipServiceImpl.java` - Updated method
- `src/main/java/com/example/controller/MembershipController.java` - Added endpoints and logging
- `src/main/resources/templates/test-memberships.html` - New debug page
- `src/main/resources/application.properties` - Logging config

## Next Steps

1. Run the test page
2. Report results here:
   - What does regular endpoint show? (1 or 2)
   - What does debug endpoint show? (1 or 2)
   - Any errors in server logs?
   - Any errors in browser console?

---

**Open http://localhost:8080/api/memberships/test and let's debug!** 🔍
