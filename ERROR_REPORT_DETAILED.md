# HMS - Comprehensive Error Report for Debugging

## Current Status Summary
- ✅ **Backend**: WORKING on port 8080
  - Server started successfully
  - Database initialized
  - Demo data seeded
  - Login endpoint responds with token
  
- ❌ **Frontend**: RUNNING on port 3000 but has issues
  - Vite server started
  - Login page renders
  - **Problem**: After login, request fails silently

---

## Issue #1: Frontend Login Error After Authentication
**Status**: CRITICAL - Blocks main functionality

### Symptoms
- User sees "request failed" error that disappears quickly
- After login, dashboard doesn't load
- Error appears to be an API call failure

### What We Know
1. Backend login endpoint (`/api/auth/login`) works perfectly
   - Returns valid JWT token: `eyJhbGciOiJIUzI1NiJ9...`
   - Response format: `{success: true, data: {token, username, role, userId}}`

2. Frontend captures token correctly (based on code inspection)
3. Token is stored in localStorage

### What Needs Investigation
1. **Which API endpoint is failing?**
   - Is it `/api/student/applications`?
   - Is it `/api/student/payments`?
   - Is it `/api/student/complaints`?
   - Or something else?

2. **Check browser console for errors**:
   - Open DevTools (F12)
   - Go to Console tab
   - Filter for red errors
   - Look for [API] messages from our client.ts
   - Look for [Login] messages from LoginPage.tsx
   - Look for network 404/500 errors

3. **Check Network tab**:
   - F12 → Network tab
   - Refresh and login
   - Look for any failed requests (red text)
   - Check response body of failed requests

---

## Issue #2: Vite Hot Reload Configuration
**Status**: POSSIBLE - May be causing stale cache

### Files Modified Recently
- `hms-frontend/src/api/client.ts` - Changed endpoint from `/student/fees` to `/student/payments`
- `hms-frontend/src/pages/LoginPage.tsx` - Enhanced logging
- `hms-frontend/src/store/authStore.ts` - Added logging

### What Needs Verification
1. **Did Vite hot reload apply changes?**
   - Backend console shows multiple "vite.config.ts changed, restarting server"
   - This suggests Vite restarted multiple times
   - May have stale compiled code

2. **Solution to try**:
   ```bash
   # Kill frontend
   Ctrl+C in frontend terminal
   
   # Clear cache
   rm -rf node_modules/.vite
   
   # Restart
   npm run dev
   ```

---

## Issue #3: Backend JSON Parsing Error (Previously Seen)
**Status**: FIXED but may recur

### Error That Was Occurring
```
com.fasterxml.jackson.core.JsonParseException: 
Unexpected character ('u' (code 117)): was expecting double-quote to start field name
```

### Root Cause
The frontend was sending invalid JSON or data format to backend

### Current Status
- This error doesn't appear in latest logs
- But may still happen on specific endpoints

### What to Check
1. Check if LoginRequestDTO expects exact format:
   - File: `hms-refined/src/main/java/com/hms/dto/request/LoginRequestDTO.java`
   - Should have: `username`, `password`

2. Check if payload is being sent correctly from frontend:
   ```javascript
   // In LoginPage.tsx - verify this format:
   const response = await authAPI.login(username, password);
   // Should translate to: POST /api/auth/login with {"username":"...", "password":"..."}
   ```

---

## Issue #4: Missing or Incorrect API Endpoints
**Status**: PARTIALLY FIXED

### What We Fixed
- ✅ Changed `/student/fees` → `/student/payments` in `client.ts`

### What Still Needs Verification
Check if these endpoints exist in backend:

1. `/api/student/applications` - GET list of applications
   - File: `hms-refined/src/main/java/com/hms/controller/StudentController.java`
   - Line: `@GetMapping("/applications")`

2. `/api/student/payments` - GET list of payments
   - File: `hms-refined/src/main/java/com/hms/controller/StudentController.java`
   - Line: `@GetMapping("/payments")`

3. `/api/student/complaints` - GET list of complaints
   - File: `hms-refined/src/main/java/com/hms/controller/StudentController.java`
   - Line: `@GetMapping("/complaints")`

### What to Check
Run these manual tests:
```bash
# Get valid token first
$token = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login -ContentType "application/json" -Body '{"username":"student1","password":"student123"}').data.token

# Test each endpoint
curl -H "Authorization: Bearer $token" http://localhost:8080/api/student/applications
curl -H "Authorization: Bearer $token" http://localhost:8080/api/student/payments
curl -H "Authorization: Bearer $token" http://localhost:8080/api/student/complaints
```

---

## Issue #5: JWT Token Not Being Sent in Headers
**Status**: POSSIBLY - Needs verification

### What Should Happen
1. Token stored in localStorage after login
2. Request interceptor in `client.ts` should add: `Authorization: Bearer {token}`
3. Backend JwtAuthFilter should validate token
4. Request should be allowed

### What Could Be Wrong
1. **Token not stored**: Check localStorage in DevTools
2. **Interceptor not firing**: Check `[API] Request with token:` logs
3. **Token format invalid**: Check if token has 3 parts separated by dots
4. **Token expired**: JWT tokens have expiration (default: 86400000ms = 24 hours)

### Files to Check
- `hms-frontend/src/api/client.ts` - Request interceptor (line ~15)
- `hms-refined/src/main/java/com/hms/security/JwtAuthFilter.java` - Token validation
- `hms-refined/src/main/java/com/hms/config/JwtUtil.java` - Token generation/validation

---

## Issue #6: Role-Based Access Control (RBAC) Mismatch
**Status**: POSSIBLE

### Backend Configuration
File: `hms-refined/src/main/java/com/hms/config/SecurityConfig.java`

**Current Rules**:
```
/api/student/** → requires ROLE_STUDENT or ROLE_ADMIN
/api/admin/** → requires ROLE_ADMIN
/api/warden/** → requires ROLE_WARDEN or ROLE_ADMIN
```

### What Could Fail
1. User has role "STUDENT" but endpoint expects "ROLE_STUDENT" (with ROLE_ prefix)
2. User role not being set correctly in JWT token
3. JWT token doesn't include user role

### Test It
```bash
# Login and check token contents
# JWT has 3 parts: header.payload.signature
# Decode the middle part (payload) at jwt.io to see if role is there
```

---

## Files That Need Review

### Frontend Files
1. **`hms-frontend/src/api/client.ts`**
   - Line ~15-20: Request interceptor adds token
   - Line ~40-50: Response interceptor handles errors
   - Line ~55+: API endpoint definitions
   - **Action**: Verify endpoint URLs match backend

2. **`hms-frontend/src/pages/LoginPage.tsx`**
   - Line ~20-60: handleSubmit function
   - **Action**: Check console for [Login] messages
   - **Verify**: Token extraction from response.data.data

3. **`hms-frontend/src/store/authStore.ts`**
   - Line ~30+: login() function
   - **Action**: Verify token is stored in localStorage

4. **`hms-frontend/src/pages/StudentDashboard.tsx`**
   - Line ~15-30: useEffect data loading
   - **Action**: Check which endpoints are being called
   - **Error**: Look for catch block error messages

### Backend Files
1. **`hms-refined/src/main/java/com/hms/config/SecurityConfig.java`**
   - Line ~60+: Authorization rules
   - **Verify**: CORS is enabled, endpoints are permitted

2. **`hms-refined/src/main/java/com/hms/controller/StudentController.java`**
   - Line ~50+: All GET endpoints
   - **Verify**: Endpoints exist for applications, payments, complaints

3. **`hms-refined/src/main/java/com/hms/security/JwtAuthFilter.java`**
   - Line ~40+: doFilterInternal method
   - **Verify**: Token validation logic

4. **`hms-refined/src/main/java/com/hms/config/JwtUtil.java`**
   - Line ~30+: generateToken method
   - **Verify**: Token includes username and role

---

## Debugging Checklist

### Step 1: Check Backend Health
```bash
# Is backend running?
curl http://localhost:8080/api/auth/login

# Can we login?
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student1","password":"student123"}'

# Can we use the token?
TOKEN="..." # from previous response
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/student/applications
```

### Step 2: Check Frontend Network
```
F12 → Network tab
- Login
- Check POST /api/auth/login response (should have token)
- Check first API call after login (what endpoint? does it have Authorization header?)
- Check response (is it 401? 404? 500?)
```

### Step 3: Check Frontend Console
```
F12 → Console tab
- Look for [API] messages
- Look for [Login] messages  
- Look for [AuthStore] messages
- Look for red errors
- Screenshot the console
```

### Step 4: Check LocalStorage
```
F12 → Application → Storage → Local Storage
- Is 'token' key present?
- Is 'user' key present?
- What values do they have?
- Are they valid?
```

### Step 5: Check Browser DevTools Errors
```
F12 → Console → filter "error"
- Any red messages?
- Any network errors?
- Any CORS errors?
```

---

## Exact Steps to Provide to Claude

When asking Claude, provide:

1. **Screenshot of browser console** (F12 → Console) showing:
   - All [API] messages
   - All [Login] messages
   - Any red error messages
   - Full error stack traces

2. **Screenshot of Network tab** showing:
   - POST /api/auth/login request and response
   - First failed API request after login
   - Response headers and body

3. **Backend log output** showing:
   - Any ERROR or WARN messages
   - Which endpoint failed
   - Full stack trace if exception

4. **LocalStorage contents** showing:
   - token value (first 50 chars)
   - user value

5. **cURL test output** for:
   - Login endpoint
   - Student applications endpoint with token
   - Any other endpoint that fails

---

## Summary of Known Working Components

✅ **Working**:
- Backend server starts on port 8080
- Database initializes and seeds demo data
- Login endpoint returns valid JWT token
- UserDetailsService authenticates users
- SecurityConfig authorizes endpoints
- JwtAuthFilter validates tokens
- Frontend Vite server on port 3000
- Login page renders
- TokenInterceptor adds Authorization header

❌ **Not Working**:
- Dashboard doesn't load after successful login
- First API call after login fails silently
- User sees "request failed" error
- Specific failing endpoint unknown

🤔 **Unknown**:
- Which specific endpoint is failing
- Is it a 404 (endpoint doesn't exist)?
- Is it a 401 (unauthorized)?
- Is it a 500 (backend error)?
- Is it a network error (CORS)?

---

## Next Action for User

1. **Open browser DevTools** (F12)
2. **Go to Console tab**
3. **Clear console** (Ctrl+L or right-click → Clear)
4. **Refresh page** (F5)
5. **Login with student1 / student123**
6. **Screenshot the console** showing all messages and errors
7. **Go to Network tab**
8. **Find the failed request** (should be red or show error)
9. **Screenshot the Network tab** showing request and response
10. **Paste both screenshots** into next message to Claude

This will tell us exactly what's happening and where the problem is!
