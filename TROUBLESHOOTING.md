# HMS Troubleshooting & Debugging Guide

## Quick Diagnostic

### Step 1: Check Backend Logs
Look for this in your backend terminal:
```
[Auth] Login success: student1
```
If you see this, **login is working on the backend**.

### Step 2: Check Frontend Console
Open browser developer tools: **F12 → Console**

Look for these logs (in order):
```
[API] Logging in: student1
[Login] Attempting login with: student1
[Login] Full response: {...}
[Login] Token received: eyJhbGc...
[Login] Storing token and user: {user: {...}, tokenLength: 123}
[AuthStore] Storing token of length: 123
[AuthStore] Storing user: student1 STUDENT
```

If you don't see all of these, the process stopped at that point.

---

## Common Issues & Solutions

### Issue 1: "No token received from server"

**What it means**: The login endpoint responded but didn't include a token

**Debug steps**:
1. Check `[Login] Full response:` in browser console
2. Should look like:
```javascript
{
  success: true,
  data: {
    token: "eyJhbGciOiJIUzI1NiJ9.eyJzdWI...",
    tokenType: "Bearer",
    username: "student1",
    role: "STUDENT",
    userId: 5
  }
}
```

3. If `data` is empty or undefined, check backend login endpoint

### Issue 2: "Invalid token format received"

**What it means**: Token doesn't have the right JWT format (should have 2 dots)

**Debug steps**:
1. Check `[Login] Token received:` in console
2. Valid JWT token example: `eyJhbGciOiJIUzI1NiJ9.eyJzdWI...bW9yZSI6dHJ1ZX0.xxx`
3. Invalid example: `token_without_dots`
4. If invalid, backend is not generating tokens correctly

### Issue 3: JWT filter error: "JWT strings must contain exactly 2 period characters"

**What it means**: A request was made with an invalid token

**Debug steps**:
1. This happens on the **first request after login**
2. Check if token is being stored: `localStorage.getItem('token')`
3. Check browser DevTools → Application → Storage → Local Storage → Look for `token` key

**Solutions**:
- Clear localStorage: F12 → Application → Storage → Clear All
- Refresh page
- Try login again

### Issue 4: "Network Error" or "Failed to connect to backend"

**What it means**: Frontend can't reach backend

**Debug steps**:
```bash
# Check if backend is running
curl -i http://localhost:8080/api/auth/login

# Should respond with error (no token provided) but NOT network error
```

**Solutions**:
- Ensure backend is running: `mvn spring-boot:run`
- Backend must be on port 8080
- Frontend must be on port 3000

### Issue 5: CORS Error

**Error in console**: "Access to XMLHttpRequest ... blocked by CORS policy"

**Solutions**:
- Ensure SecurityConfig has CORS bean
- Backend must be restarted after adding CORS
- Clear browser cache: Ctrl+Shift+Delete

---

## Manual Testing Steps

### Step 1: Test Backend Directly

Open PowerShell/Terminal and run:

```bash
# Login request
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student1","password":"student123"}'
```

**Expected response**:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWI...",
    "tokenType": "Bearer",
    "username": "student1",
    "role": "STUDENT",
    "userId": 5
  }
}
```

If this works, backend is OK. Copy the token and test next step.

### Step 2: Test with Token

```bash
TOKEN="eyJhbGc..."  # Paste token from previous response

curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/auth/me
```

**Expected response**: Your user info
**If error**: Token format is wrong or expired

### Step 3: Test Student Endpoint

```bash
TOKEN="eyJhbGc..."

curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/student/applications
```

**Expected response**: List of applications (empty array is OK)
**If error**: Check token validity

---

## Browser DevTools Debugging

### 1. Network Tab
- F12 → Network
- Login
- Look for POST `/api/auth/login`
- Click it
- Check **Response** tab - should show token

### 2. Storage Tab
- F12 → Application → Storage → Local Storage
- Look for two keys:
  - `token` (should be long string with dots)
  - `user` (should be JSON object)

### 3. Console
- Check for all debug logs starting with `[`
- Look for errors in red

---

## Reset & Fresh Start

If everything is broken:

### 1. Clear Browser
```
F12 → Application → Storage → Clear Site Data
```

### 2. Clear Backend Data
```bash
# Stop backend: Ctrl+C
# Clear compiled classes
mvn clean

# Restart backend
mvn spring-boot:run
```

### 3. Fresh Frontend
```bash
cd hms-frontend
# Clear cache
rm -rf node_modules
npm install
npm run dev
```

---

## Verification Checklist

Before considering it working:

- [ ] Backend starts without errors
- [ ] Frontend starts without errors
- [ ] Browser opens to http://localhost:3000
- [ ] Login page appears
- [ ] Enter `student1` / `student123`
- [ ] Click Login
- [ ] See `[Login] Token received: eyJ...` in console
- [ ] Redirected to Student Dashboard
- [ ] Dashboard shows statistics
- [ ] NO errors in browser console
- [ ] NO JWT errors in backend logs

---

## Debug Commands

### See all logs from backend
```bash
cd hms-refined
mvn spring-boot:run | grep -i jwt
```

### See all logs from frontend
```bash
# In browser console:
localStorage.debug = '*'
location.reload()
```

### Check what's stored locally
```javascript
// Run in browser console:
console.log('Token:', localStorage.getItem('token'))
console.log('User:', localStorage.getItem('user'))
```

### Test token validation
```javascript
// In browser console:
const token = localStorage.getItem('token')
const parts = token.split('.')
console.log('Token parts:', parts.length, '(should be 3)')
```

---

## Contact Points for Issues

**If stuck at Login page**:
- Check backend logs for "Login success"
- Check browser console for token
- Run manual cURL test

**If stuck on Dashboard loading**:
- Check `Authorization: Bearer` header being sent
- Run manual endpoint test with token
- Check backend logs for JWT errors

**If no data on Dashboard**:
- Check student endpoint manually
- Verify token validity
- Check backend queries in logs

---

## Next Steps

1. Open fresh browser
2. Go to http://localhost:3000
3. Login with `student1` / `student123`
4. Open DevTools (F12)
5. Check console for all `[Login]` messages
6. Report any errors or missing messages

Good luck! 🚀
