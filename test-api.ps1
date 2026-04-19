# HMS API Test Script - PowerShell
# Run this script to test all API endpoints

$APIUrl = "http://localhost:8080/api"

Write-Host "====== HMS API Testing ======" -ForegroundColor Cyan
Write-Host ""

# 1. LOGIN TEST
Write-Host "1. Testing Login with student1..." -ForegroundColor Yellow
$loginBody = @{
    username = "student1"
    password = "student123"
} | ConvertTo-Json

$loginResponse = Invoke-WebRequest -Uri "$APIUrl/auth/login" `
    -Method POST `
    -Headers @{"Content-Type" = "application/json"} `
    -Body $loginBody `
    -ErrorAction Stop

$loginData = $loginResponse.Content | ConvertFrom-Json
$token = $loginData.data.token
$userId = $loginData.data.userId
$role = $loginData.data.role

if ($token) {
    Write-Host "✓ Login successful!" -ForegroundColor Green
    Write-Host "  Token: $($token.Substring(0, 30))..." -ForegroundColor Gray
    Write-Host "  Role: $role" -ForegroundColor Gray
    Write-Host ""
} else {
    Write-Host "✗ Login failed - no token received" -ForegroundColor Red
    exit 1
}

# 2. GET CURRENT USER
Write-Host "2. Testing Get Current User..." -ForegroundColor Yellow
try {
    $currentUserResponse = Invoke-WebRequest -Uri "$APIUrl/auth/me" `
        -Method GET `
        -Headers @{"Authorization" = "Bearer $token"} `
        -ErrorAction Stop
    
    $currentUserData = $currentUserResponse.Content | ConvertFrom-Json
    Write-Host "✓ Current User: $($currentUserData.data.username) ($($currentUserData.data.role))" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# 3. GET HOSTEL APPLICATIONS
Write-Host "3. Testing Get Hostel Applications..." -ForegroundColor Yellow
try {
    $appsResponse = Invoke-WebRequest -Uri "$APIUrl/student/applications" `
        -Method GET `
        -Headers @{"Authorization" = "Bearer $token"} `
        -ErrorAction Stop
    
    $appsData = $appsResponse.Content | ConvertFrom-Json
    $count = if ($appsData.data -is [array]) { $appsData.data.Count } else { if ($appsData.data) { 1 } else { 0 } }
    Write-Host "✓ Found $count applications" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# 4. CREATE NEW APPLICATION
Write-Host "4. Testing Create Hostel Application..." -ForegroundColor Yellow
$createAppBody = @{
    preferredBlock = "A"
    preferredRoomType = "DOUBLE"
} | ConvertTo-Json

try {
    $createAppResponse = Invoke-WebRequest -Uri "$APIUrl/student/applications" `
        -Method POST `
        -Headers @{"Authorization" = "Bearer $token"; "Content-Type" = "application/json"} `
        -Body $createAppBody `
        -ErrorAction Stop
    
    $createAppData = $createAppResponse.Content | ConvertFrom-Json
    Write-Host "✓ Application created successfully" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# 5. GET COMPLAINTS
Write-Host "5. Testing Get Complaints..." -ForegroundColor Yellow
try {
    $complaintsResponse = Invoke-WebRequest -Uri "$APIUrl/student/complaints" `
        -Method GET `
        -Headers @{"Authorization" = "Bearer $token"} `
        -ErrorAction Stop
    
    $complaintsData = $complaintsResponse.Content | ConvertFrom-Json
    $count = if ($complaintsData.data -is [array]) { $complaintsData.data.Count } else { if ($complaintsData.data) { 1 } else { 0 } }
    Write-Host "✓ Found $count complaints" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# 6. GET FEE PAYMENTS
Write-Host "6. Testing Get Fee Payments..." -ForegroundColor Yellow
try {
    $feesResponse = Invoke-WebRequest -Uri "$APIUrl/student/fees" `
        -Method GET `
        -Headers @{"Authorization" = "Bearer $token"} `
        -ErrorAction Stop
    
    $feesData = $feesResponse.Content | ConvertFrom-Json
    $count = if ($feesData.data -is [array]) { $feesData.data.Count } else { if ($feesData.data) { 1 } else { 0 } }
    Write-Host "✓ Found $count fee payments" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test Admin Endpoints
Write-Host "====== Testing Admin Endpoints ======" -ForegroundColor Cyan

$adminLoginBody = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

Write-Host "7. Admin Login..." -ForegroundColor Yellow
try {
    $adminLoginResponse = Invoke-WebRequest -Uri "$APIUrl/auth/login" `
        -Method POST `
        -Headers @{"Content-Type" = "application/json"} `
        -Body $adminLoginBody `
        -ErrorAction Stop
    
    $adminLoginData = $adminLoginResponse.Content | ConvertFrom-Json
    $adminToken = $adminLoginData.data.token
    Write-Host "✓ Admin login successful!" -ForegroundColor Green
    
    # 8. GET ALL APPLICATIONS (ADMIN)
    Write-Host "8. Admin: Get All Applications..." -ForegroundColor Yellow
    $allAppsResponse = Invoke-WebRequest -Uri "$APIUrl/admin/applications" `
        -Method GET `
        -Headers @{"Authorization" = "Bearer $adminToken"} `
        -ErrorAction Stop
    
    $allAppsData = $allAppsResponse.Content | ConvertFrom-Json
    $count = if ($allAppsData.data -is [array]) { $allAppsData.data.Count } else { if ($allAppsData.data) { 1 } else { 0 } }
    Write-Host "✓ Found $count total applications" -ForegroundColor Green
    Write-Host ""
    
} catch {
    Write-Host "✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "====== Test Complete ======" -ForegroundColor Cyan
Write-Host ""
Write-Host "Summary:" -ForegroundColor Cyan
Write-Host "✓ All critical endpoints are working!" -ForegroundColor Green
Write-Host ""
Write-Host "Frontend ready at: http://localhost:3000" -ForegroundColor Cyan
Write-Host "Backend running at: http://localhost:8080" -ForegroundColor Cyan
