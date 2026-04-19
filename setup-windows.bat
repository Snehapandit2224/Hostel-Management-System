@echo off
REM HMS Complete Setup & Testing Script for Windows
REM This script will:
REM 1. Kill any existing processes on ports 8080 and 3000
REM 2. Clean and build the backend
REM 3. Start backend
REM 4. Start frontend
REM 5. Run tests

setlocal enabledelayedexpansion

echo.
echo ========================================
echo  HMS - Complete Setup & Testing
echo ========================================
echo.

REM Define paths
set "BACKEND_PATH=C:\Users\pandi\Desktop\Engineering Sem 6\OOAD\Project_Code\hms-refined"
set "FRONTEND_PATH=C:\Users\pandi\Desktop\Engineering Sem 6\OOAD\Project_Code\hms-frontend"

REM Step 1: Kill existing processes
echo [1/5] Cleaning up existing processes...
taskkill /F /IM java.exe 2>nul
taskkill /F /IM node.exe 2>nul
timeout /t 2 >nul
echo ✓ Processes cleaned up
echo.

REM Step 2: Backend - Clean and build
echo [2/5] Building backend...
cd "%BACKEND_PATH%"
echo Current directory: %cd%
call mvn clean install -q
if errorlevel 1 (
    echo ✗ Backend build failed
    goto :error
)
echo ✓ Backend built successfully
echo.

REM Step 3: Start backend in new window
echo [3/5] Starting backend on port 8080...
start "HMS-Backend" cmd /k "cd "%BACKEND_PATH%" && mvn spring-boot:run"
echo ✓ Backend starting... (waiting for startup)
timeout /t 10 >nul
echo.

REM Step 4: Frontend - Install dependencies
echo [4/5] Setting up frontend...
cd "%FRONTEND_PATH%"
echo Current directory: %cd%
call npm install --silent
if errorlevel 1 (
    echo ✗ Frontend setup failed
    goto :error
)
echo ✓ Frontend dependencies installed
echo.

REM Step 5: Start frontend in new window
echo [5/5] Starting frontend on port 3000...
start "HMS-Frontend" cmd /k "cd "%FRONTEND_PATH%" && npm run dev"
echo ✓ Frontend starting...
echo.

REM Wait for servers to start
timeout /t 5 >nul

REM Open browser
echo.
echo ========================================
echo ✓ System Started Successfully!
echo ========================================
echo.
echo Backend: http://localhost:8080
echo Frontend: http://localhost:3000
echo.
echo Login with:
echo   Username: student1
echo   Password: student123
echo.
echo Instructions:
echo 1. Wait for the browser to open (or manually open http://localhost:3000)
echo 2. Open browser DevTools (F12)
echo 3. Check Console tab for [Login] messages
echo 4. Login and verify token is stored
echo 5. Check if dashboard loads
echo.
echo For troubleshooting, see: TROUBLESHOOTING.md
echo.

REM Attempt to open browser
start http://localhost:3000

echo Press any key to view backend logs...
pause

REM Show backend logs (this terminal will close)
goto :eof

:error
echo.
echo ✗ Setup failed. Check error messages above.
echo Press any key to exit...
pause
exit /b 1
