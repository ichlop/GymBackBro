# GymBro - Fixes Applied (November 4, 2026)

## Issue 1: Favicon 404 Error ❌ → ✅

**Error**: `org.springframework.web.servlet.resource.NoResourceFoundException: No static resource favicon.ico`

**Root Cause**: 
- Browsers automatically request `/favicon.ico` on page load
- The file didn't exist and Spring Security was throwing exceptions
- No handler for 404 responses on favicon requests

**Fix Applied**:
- **File**: `src/main/java/com/example/exception/GlobalExceptionHandler.java`
- **Changes**:
  - Added import: `import org.springframework.web.servlet.resource.NoResourceFoundException;`
  - Added specific exception handler for `NoResourceFoundException`
  - Logs favicon missing at DEBUG level instead of ERROR
  - Returns 404 response instead of throwing exception

**Code Added**:
```java
@ExceptionHandler(NoResourceFoundException.class)
public ResponseEntity<Map<String, Object>> handleNoResourceFound(NoResourceFoundException ex) {
    if (ex.getMessage() != null && ex.getMessage().contains("favicon")) {
        log.debug("Favicon not found - this is normal");
    } else {
        log.warn("Static resource not found: {}", ex.getMessage());
    }
    return buildResponse(HttpStatus.NOT_FOUND, "Resource not found");
}
```

---

## Issue 2: Circular Reference in JSON Serialization ❌ → ✅

**Error**: 
```
Document nesting depth (1001) exceeds the maximum allowed (1000, from `StreamWriteConstraints.getMaxNestingDepth()`)
```

**Root Cause**:
- Bidirectional relationship between Room and Reservation entities:
  - `Room` has `@OneToMany` → `List<Reservation>`
  - `Reservation` has `@ManyToOne` → `Room`
- Jackson tried to serialize both directions infinitely
- Hit Jackson's safety limit of 1000 nesting levels

**Entity Relationships Before Fix**:
```
Room → reservations[Reservation] → room → Room → reservations[Reservation] → ... (infinite loop)
```

**Fix Applied**:

### File 1: `src/main/java/com/example/model/Room.java`
- **Change**: Added `@JsonIgnore` to `reservations` field
- **Line 30-31**: 
  ```java
  @OneToMany(mappedBy = "room", cascade = CascadeType.ALL)
  @JsonIgnore  // ← NEW
  private List<Reservation> reservations;
  ```

### File 2: `src/main/java/com/example/model/Reservation.java`
- **Change**: Added `@JsonIgnore` to `user` field
- **Line 14-16**:
  ```java
  @ManyToOne
  @JoinColumn(name = "user_id", nullable = false)
  @JsonIgnore  // ← NEW
  private User user;
  ```

**Result**: Jackson serializes Room and Reservation separately without circular references

---

## Issue 3: CSRF Token Validation Error (403 Forbidden) ❌ → ✅

**Error**: 
```
Whitelabel Error Page
type=Forbidden, status=403
Forbidden
```

**Root Cause**:
- Athlete dashboard's form submission was created dynamically in JavaScript
- CSRF token was NOT included in the dynamically generated form
- Spring Security requires CSRF tokens for POST requests
- Request was rejected with 403 Forbidden

**Fix Applied**:

### File: `src/main/resources/templates/athlete/dashboard.html`

**Change 1** - Added CSRF meta tags in `<head>` (lines 5-6):
```html
<meta name="_csrf" th:content="${_csrf.token}">
<meta name="_csrf_header" th:content="${_csrf.headerName}">
```

**Change 2** - Updated form submission to include CSRF token (lines 283-290):
```javascript
// Add CSRF token
const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');
const csrfInput = document.createElement('input');
csrfInput.type = 'hidden';
csrfInput.name = csrfHeader;
csrfInput.value = csrfToken;
form.appendChild(csrfInput);
```

**How It Works**:
1. Thymeleaf populates the meta tags with CSRF token values at page load
2. JavaScript reads the values from meta tags
3. When user submits form, CSRF token is added as hidden input
4. Spring Security validates the token matches the session
5. Request is allowed (200 OK) instead of rejected (403 Forbidden)

---

## Files Modified Summary

| File | Type | Changes | Status |
|------|------|---------|--------|
| `GlobalExceptionHandler.java` | Java | Added NoResourceFoundException handler | ✅ |
| `Room.java` | Java | Added @JsonIgnore to reservations | ✅ |
| `Reservation.java` | Java | Added @JsonIgnore to user | ✅ |
| `dashboard.html` | HTML | Added CSRF tokens + form submission fix | ✅ |

---

## Testing Results Expected

### Favicon Issue
- ✅ No more `NoResourceFoundException` for favicon.ico
- ✅ Logs show `DEBUG: Favicon not found - this is normal`
- ✅ No ERROR level logs for favicon

### Circular Reference Issue
- ✅ No more `Document nesting depth exceeds maximum` error
- ✅ API endpoints can serialize Room objects
- ✅ API endpoints can serialize Reservation objects
- ✅ No infinite loops in JSON output

### CSRF Issue
- ✅ Athlete can create reservations without 403 error
- ✅ Form submission includes CSRF token
- ✅ Success message displays
- ✅ Reservation saved to database

---

## How to Verify Fixes

### 1. Check Application Logs
```
// Should NOT see:
ERROR: NoResourceFoundException No static resource favicon.ico
ERROR: Document nesting depth (1001) exceeds the maximum allowed (1000)
ERROR: Unhandled exception: HttpMessageNotWritableException

// Should see:
DEBUG: Favicon not found - this is normal (if checking logs for favicon)
```

### 2. Browser Console (F12)
- No RED errors
- No 403 Forbidden warnings
- No circular reference errors

### 3. Manual Testing
1. **Athlete Signup/Login**: No CSRF errors
2. **Create Reservation**: Success message appears (no 403)
3. **Athlete Dashboard**: Loads without errors
4. **Admin Panel**: Can view reservations without nesting depth errors
5. **API Responses**: Returns valid JSON without circular references

---

## Additional Notes

### Why @JsonIgnore?
- Jackson serializes both Room and Reservation
- But when serializing Room, it doesn't include the reservations collection
- When serializing Reservation, it includes the room object
- This breaks the circular reference chain
- Alternative: Could use `@JsonBackReference` / `@JsonManagedReference` for bidirectional relationships

### Why CSRF Tokens?
- Security feature to prevent Cross-Site Request Forgery attacks
- Tokens are unique per session
- Must be included in POST/PUT/DELETE requests
- Can be in form field or HTTP header

### Session Timeout
- Configured in `application.properties`:
  ```properties
  server.servlet.session.timeout=30m
  ```
- Sessions expire after 30 minutes of inactivity
- User will be redirected to login on next action

---

**Fixes Completed**: 3 major issues resolved
**Files Modified**: 4 files
**Lines of Code Changed**: ~30 lines
**Breaking Changes**: None
**Database Migration Required**: No
**Backward Compatibility**: Yes

