# HMS - Quick Start (After All Fixes)

## What Was Fixed ✅

1. **JWT Filter** - Now properly handles empty tokens
2. **Frontend Login** - Improved error handling and validation
3. **Token Storage** - Better logging to debug issues
4. **API Client** - Enhanced request interceptor with logging
5. **Dashboard** - Better error display

---

## Run It (Choose One Method)

### Method 1: Automated (Recommended)
```bash
cd "C:\Users\pandi\Desktop\Engineering Sem 6\OOAD\Project_Code"
setup-windows.bat
```
This will:
- Kill any existing processes
- Build backend
- Start both servers
- Open browser automatically
- ✨ Done!

### Method 2: Manual

**Terminal 1 - Backend**:
```bash
cd "C:\Users\pandi\Desktop\Engineering Sem 6\OOAD\Project_Code\hms-refined"
mvn clean spring-boot:run
```

**Terminal 2 - Frontend**:
```bash
cd "C:\Users\pandi\Desktop\Engineering Sem 6\OOAD\Project_Code\hms-frontend"
npm install
npm run dev
```

Then open browser: `http://localhost:3000`

---

## Test Login

1. **Open DevTools**: F12
2. **Go to Console tab**
3. **See these logs** (in order):
   - `[API] Logging in: student1`
   - `[Login] Attempting login with: student1`
   - `[Login] Token received: eyJhbGc...`
   - `[AuthStore] Storing user: student1 STUDENT`

4. **You're redirected to Dashboard**
5. **Dashboard shows your data**

✅ **Success!**

---

## Demo Credentials

```
Username: student1
Password: student123

OR

Username: admin
Password: admin123

OR

Username: warden1
Password: warden123
```

---

## If It Doesn't Work

### Check 1: Are both servers running?
- Backend on port 8080: `curl http://localhost:8080/h2-console`
- Frontend on port 3000: Check browser

### Check 2: Open Browser Console (F12)
- Look for error messages
- Screenshot and share with us

### Check 3: Check Backend Logs
- Look for `[Auth] Login success: student1`
- Look for JWT errors

### Check 4: Full Troubleshooting
- See `TROUBLESHOOTING.md`

---

## Verify Everything Works

### Checklist
- [ ] Backend starts without errors
- [ ] Frontend starts without errors
- [ ] Login page appears at http://localhost:3000
- [ ] Enter credentials and click Login
- [ ] See token in console logs: `[Login] Token received:`
- [ ] Redirected to dashboard
- [ ] Dashboard loads with data
- [ ] NO red errors in browser console
- [ ] NO JWT errors in backend logs

---

## Next Steps After Login

### As Student (student1):
1. View hostel applications
2. Create new application
3. View complaints
4. View fee payments

### As Admin (admin):
1. View all student applications
2. Approve/reject applications

### As Warden (warden1):
1. View complaints to validate
2. View maintenance tasks

---

## Files Changed

**Backend**:
- ✅ `SecurityConfig.java` - CORS + token validation
- ✅ `JwtAuthFilter.java` - Better empty token handling
- ✅ `FeePaymentRepository.java` - Fixed query

**Frontend**:
- ✅ `LoginPage.tsx` - Better error handling
- ✅ `authStore.ts` - Added logging
- ✅ `client.ts` - Enhanced interceptors
- ✅ `StudentDashboard.tsx` - Better error display

---

## Getting Help

### Error Messages to Share:
1. Screenshot of browser console (F12)
2. Backend log errors (terminal output)
3. Network tab details (F12 → Network → login request)

### Files to Review:
- `TROUBLESHOOTING.md` - Detailed debugging
- `FINAL_VALIDATION_REPORT.md` - Architecture overview
- `SETUP_TESTING_GUIDE.md` - Complete guide

---

## Ready? 🚀

```bash
setup-windows.bat
```

OR manually start both servers and visit `http://localhost:3000`

---

**Happy Testing!**
