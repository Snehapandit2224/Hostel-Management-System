#!/bin/bash

# HMS API Test Script
# Tests all endpoints with proper authentication

API_URL="http://localhost:8080/api"
TOKEN=""
STUDENT_ID=""

echo "====== HMS API Testing ======"
echo ""

# 1. LOGIN TEST
echo "1. Testing Login..."
LOGIN_RESPONSE=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"student1","password":"student123"}')

echo "Login Response:"
echo "$LOGIN_RESPONSE" | jq . 2>/dev/null || echo "$LOGIN_RESPONSE"

# Extract token
TOKEN=$(echo "$LOGIN_RESPONSE" | jq -r '.data.token' 2>/dev/null)
STUDENT_ID=$(echo "$LOGIN_RESPONSE" | jq -r '.data.userId' 2>/dev/null)

if [ -z "$TOKEN" ] || [ "$TOKEN" = "null" ]; then
  echo "❌ Login failed - no token received"
  exit 1
fi

echo "✅ Token obtained: ${TOKEN:0:30}..."
echo ""

# 2. GET CURRENT USER
echo "2. Testing Get Current User..."
curl -s -X GET "$API_URL/auth/me" \
  -H "Authorization: Bearer $TOKEN" | jq . 2>/dev/null || echo "Failed"
echo ""

# 3. GET STUDENT PROFILE
echo "3. Testing Get Student Profile..."
curl -s -X GET "$API_URL/student/profile" \
  -H "Authorization: Bearer $TOKEN" | jq . 2>/dev/null || echo "Failed"
echo ""

# 4. GET STUDENT APPLICATIONS
echo "4. Testing Get Hostel Applications..."
curl -s -X GET "$API_URL/student/applications" \
  -H "Authorization: Bearer $TOKEN" | jq . 2>/dev/null || echo "Failed"
echo ""

# 5. CREATE NEW APPLICATION
echo "5. Testing Create Hostel Application..."
curl -s -X POST "$API_URL/student/applications" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "preferredBlock": "A",
    "preferredRoomType": "DOUBLE"
  }' | jq . 2>/dev/null || echo "Failed"
echo ""

# 6. GET COMPLAINTS
echo "6. Testing Get Complaints..."
curl -s -X GET "$API_URL/student/complaints" \
  -H "Authorization: Bearer $TOKEN" | jq . 2>/dev/null || echo "Failed"
echo ""

# 7. CREATE COMPLAINT
echo "7. Testing Create Complaint..."
curl -s -X POST "$API_URL/student/complaints" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Water leak in room",
    "description": "There is water leaking from the ceiling",
    "category": "PLUMBING",
    "priority": "HIGH",
    "location": "Room A-101"
  }' | jq . 2>/dev/null || echo "Failed"
echo ""

# 8. GET FEE PAYMENTS
echo "8. Testing Get Fee Payments..."
curl -s -X GET "$API_URL/student/fees" \
  -H "Authorization: Bearer $TOKEN" | jq . 2>/dev/null || echo "Failed"
echo ""

# Test Admin Endpoints
echo ""
echo "====== Testing Admin Endpoints ======"

# Admin Login
echo "Logging in as Admin..."
ADMIN_LOGIN=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}')

ADMIN_TOKEN=$(echo "$ADMIN_LOGIN" | jq -r '.data.token' 2>/dev/null)

if [ -z "$ADMIN_TOKEN" ] || [ "$ADMIN_TOKEN" = "null" ]; then
  echo "❌ Admin login failed"
else
  echo "✅ Admin token obtained"
  
  echo ""
  echo "9. Testing Get Applications (Admin)..."
  curl -s -X GET "$API_URL/admin/applications" \
    -H "Authorization: Bearer $ADMIN_TOKEN" | jq . 2>/dev/null || echo "Failed"
fi

echo ""
echo "====== Test Complete ======"
