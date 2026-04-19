@echo off
REM HMS API Test Script for Windows
REM Tests all endpoints with proper authentication

setlocal enabledelayedexpansion

set "API_URL=http://localhost:8080/api"
set "TOKEN="
set "STUDENT_ID="

echo ====== HMS API Testing ======
echo.

REM 1. LOGIN TEST
echo 1. Testing Login...
for /f "tokens=*" %%A in ('curl -s -X POST "%API_URL%/auth/login" ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"student1\",\"password\":\"student123\"}"') do set "LOGIN_RESPONSE=%%A"

echo Login Response:
echo !LOGIN_RESPONSE!
echo.

REM Extract token using PowerShell (Windows has PowerShell)
for /f "tokens=*" %%A in ('powershell -Command "(ConvertFrom-Json '!LOGIN_RESPONSE!').data.token"') do set "TOKEN=%%A"

if "!TOKEN!"=="" (
  echo ERROR: Login failed - no token received
  goto :eof
)

echo Token obtained: !TOKEN:~0,30!...
echo.

REM 2. GET CURRENT USER
echo 2. Testing Get Current User...
curl -s -X GET "%API_URL%/auth/me" -H "Authorization: Bearer !TOKEN!" | powershell -Command "ConvertFrom-Json | ConvertTo-Json -Depth 10"
echo.

REM 3. GET STUDENT PROFILE
echo 3. Testing Get Student Profile...
curl -s -X GET "%API_URL%/student/profile" -H "Authorization: Bearer !TOKEN!" | powershell -Command "ConvertFrom-Json | ConvertTo-Json -Depth 10"
echo.

REM 4. GET APPLICATIONS
echo 4. Testing Get Hostel Applications...
curl -s -X GET "%API_URL%/student/applications" -H "Authorization: Bearer !TOKEN!" | powershell -Command "ConvertFrom-Json | ConvertTo-Json -Depth 10"
echo.

echo ====== Test Complete ======
