# Hostel Management System — Complete API Reference
## Team J3 | PES University | OOAD Mini-Project 2025–26

---

## Base URL
```
http://localhost:8080
```

## Authentication
All protected endpoints require:
```
Authorization: Bearer <JWT_TOKEN>
```

---

## 1. Authentication Endpoints (`/api/auth`)

### POST `/api/auth/register`
Register a new user (any role).

**Request Body:**
```json
{
  "username": "student1",
  "email": "student1@pes.edu",
  "password": "student123",
  "role": "STUDENT",
  "fullName": "Siansha Bhushan",
  "usn": "PES1UG23CS574",
  "department": "CS",
  "semester": 6,
  "phoneNumber": "9900000001",
  "parentPhoneNumber": "9900000099"
}
```

**Response `201`:**
```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "username": "student1",
    "role": "STUDENT",
    "userId": 1
  }
}
```

**Register Warden (role-specific fields):**
```json
{
  "username": "warden1",
  "email": "warden1@hms.edu",
  "password": "warden123",
  "role": "WARDEN",
  "fullName": "Dr. Ramesh Kumar",
  "employeeId": "W-001",
  "assignedBlock": "A",
  "phoneNumber": "9876543210"
}
```

**Register Maintenance Staff:**
```json
{
  "username": "staff1",
  "email": "staff1@hms.edu",
  "password": "staff123",
  "role": "MAINTENANCE_STAFF",
  "fullName": "Suresh Electrician",
  "employeeId": "MS-001",
  "specialization": "ELECTRICAL"
}
```

---

### POST `/api/auth/login`
**Request:**
```json
{ "username": "student1", "password": "student123" }
```
**Response `200`:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "username": "student1",
    "role": "STUDENT",
    "userId": 5
  }
}
```

### Demo Credentials (seeded on startup):
| Username  | Password    | Role               |
|-----------|-------------|--------------------|
| admin     | admin123    | ADMIN              |
| warden1   | warden123   | WARDEN             |
| staff1    | staff123    | MAINTENANCE_STAFF  |
| staff2    | staff123    | MAINTENANCE_STAFF  |
| student1  | student123  | STUDENT            |
| student2  | student123  | STUDENT            |
| student3  | student123  | STUDENT            |
| student4  | student123  | STUDENT            |

---

### GET `/api/auth/me`
Returns current user from JWT. No body needed.

---

## 2. Student Endpoints (`/api/student`) — Role: STUDENT

### Hostel Application

#### POST `/api/student/applications`
Apply for hostel allocation.
```json
{
  "preferredBlock": "A",
  "preferredRoomType": "TRIPLE"
}
```
**Response `201`:**
```json
{
  "success": true,
  "message": "Hostel application submitted successfully",
  "data": {
    "id": 1,
    "studentId": 5,
    "studentName": "Siansha Bhushan",
    "studentUsn": "PES1UG23CS574",
    "status": "SUBMITTED",
    "preferredBlock": "A",
    "preferredRoomType": "TRIPLE",
    "allocatedRoomId": null,
    "allocatedRoomNumber": null,
    "allocatedBedId": null,
    "allocatedBedLabel": null,
    "createdAt": "2025-06-01T10:00:00"
  }
}
```

#### GET `/api/student/applications`
List all my applications.

#### GET `/api/student/applications/{id}`
Get single application by ID.

---

### Fee Payment (Factory Pattern in action)

#### POST `/api/student/payments/initiate`
```json
{
  "amount": 45000.00,
  "feeType": "HOSTEL_FEE",
  "paymentMethod": "UPI",
  "paymentMetadata": "student1@okicici",
  "semester": "2025-S1"
}
```
**paymentMethod options:** `CARD`, `UPI`, `NET_BANKING`, `RAZORPAY`

**Response `201`:**
```json
{
  "success": true,
  "message": "Payment processed",
  "data": {
    "id": 1,
    "studentName": "Siansha Bhushan",
    "amount": 45000.00,
    "feeType": "HOSTEL_FEE",
    "paymentMethod": "UPI",
    "transactionId": "UPI-A3B2C1D4E5F6",
    "status": "SUCCESS",
    "receiptNumber": "RCP-1A2B3C4D",
    "paidAt": "2025-06-01",
    "createdAt": "2025-06-01T10:05:00"
  }
}
```

**Card Payment example:**
```json
{
  "amount": 45000.00,
  "feeType": "HOSTEL_FEE",
  "paymentMethod": "CARD",
  "paymentMetadata": "tok_visa_4242424242424242",
  "semester": "2025-S1"
}
```

**Razorpay (Adapter Pattern) example:**
```json
{
  "amount": 45000.00,
  "feeType": "HOSTEL_FEE",
  "paymentMethod": "RAZORPAY",
  "paymentMetadata": "rzp_source_xyz123",
  "semester": "2025-S1"
}
```

#### GET `/api/student/payments` — My payment history
#### GET `/api/student/payments/{id}` — Single payment

---

### Complaints

#### POST `/api/student/complaints`
```json
{
  "title": "Bathroom light not working",
  "description": "The bathroom light in room A-101 has been broken for 3 days.",
  "category": "ELECTRICAL",
  "priority": "HIGH",
  "location": "Room A-101, Block A, Floor 1"
}
```
**category options:** `PLUMBING`, `ELECTRICAL`, `FURNITURE`, `CLEANLINESS`, `NETWORK`, `OTHER`
**priority options:** `LOW`, `MEDIUM`, `HIGH`, `URGENT`

**Response `201`:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "studentName": "Siansha Bhushan",
    "title": "Bathroom light not working",
    "category": "ELECTRICAL",
    "priority": "HIGH",
    "status": "NEW",
    "location": "Room A-101, Block A, Floor 1",
    "createdAt": "2025-06-01T11:00:00"
  }
}
```

#### GET `/api/student/complaints` — My complaints (newest first)
#### GET `/api/student/complaints/{id}` — Single complaint

---

### Bus Pass (NEW feature — UML fix)

#### POST `/api/student/bus-pass/apply`
```json
{
  "routeNumber": "BMTC-500C",
  "fromStop": "PES University",
  "toStop": "Jayanagar 4th Block",
  "validFrom": "2025-07-01",
  "validTo": "2025-12-31"
}
```
**Response `201`:**
```json
{
  "success": true,
  "message": "Bus pass application submitted",
  "data": {
    "id": 1,
    "studentUsn": "PES1UG23CS574",
    "routeNumber": "BMTC-500C",
    "fromStop": "PES University",
    "toStop": "Jayanagar 4th Block",
    "validFrom": "2025-07-01",
    "validTo": "2025-12-31",
    "status": "PENDING",
    "passNumber": null,
    "createdAt": "2025-06-01T12:00:00"
  }
}
```

#### GET `/api/student/bus-pass` — My bus pass applications
#### DELETE `/api/student/bus-pass/{id}/cancel` — Cancel a bus pass

---

### Notifications

#### GET `/api/student/notifications`
Returns all notifications (newest first). Observer pattern auto-creates these.
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "title": "Application Submitted",
      "message": "Your hostel application #1 has been submitted successfully.",
      "type": "APPLICATION_UPDATE",
      "referenceId": 1,
      "referenceType": "APPLICATION",
      "isRead": false,
      "createdAt": "2025-06-01T10:00:00"
    }
  ]
}
```

#### GET `/api/student/notifications/unread-count`
#### PUT `/api/student/notifications/{id}/read`
#### PUT `/api/student/notifications/read-all`

---

## 3. Warden Endpoints (`/api/warden`) — Role: WARDEN

### Application Review

#### GET `/api/warden/applications`
All applications across all students.

#### GET `/api/warden/applications/by-status?status=SUBMITTED`
Filter by status: `SUBMITTED`, `UNDER_REVIEW`, `APPROVED`, `REJECTED`, `WAITLISTED`, `ROOM_ALLOCATED`

#### PUT `/api/warden/applications/{id}/review`
Approve, reject, or waitlist. Optionally allocate room+bed immediately.
```json
{
  "decision": "APPROVED",
  "remarks": "Documents verified. Good academic record.",
  "roomId": 1,
  "bedId": 2
}
```
**decision options:** `APPROVED`, `REJECTED`, `WAITLISTED`

**Reject example:**
```json
{
  "decision": "REJECTED",
  "rejectionReason": "Student already has off-campus accommodation declared."
}
```

#### POST `/api/warden/applications/{id}/allocate?roomId=1&bedId=3`
Allocate specific room + bed (for already-approved applications).
No request body. Pass roomId and bedId as query params.

**Response `200`:**
```json
{
  "success": true,
  "message": "Room and bed allocated successfully",
  "data": {
    "id": 1,
    "status": "ROOM_ALLOCATED",
    "allocatedRoomId": 1,
    "allocatedRoomNumber": "A-101",
    "allocatedBedId": 2,
    "allocatedBedLabel": "B2",
    "updatedAt": "2025-06-02T09:00:00"
  }
}
```

---

### Complaint Management

#### GET `/api/warden/complaints`
#### GET `/api/warden/complaints/by-status?status=NEW`

#### PUT `/api/warden/complaints/{id}/validate`
```json
{
  "decision": "VALIDATED",
  "priority": "HIGH"
}
```
**Or reject:**
```json
{
  "decision": "REJECTED",
  "rejectionReason": "Duplicate complaint. Already being addressed in task #3."
}
```

#### POST `/api/warden/complaints/{id}/assign`
Assign validated complaint to a maintenance staff member.
```json
{ "staffId": 7 }
```
**Response:** Complaint status changes to `ASSIGNED`. A `MaintenanceTask` is auto-created.
Observer fires notification to staff + student.

---

### Fee Verification

#### GET `/api/warden/payments`
#### PUT `/api/warden/payments/{id}/verify`
No body needed. Marks a `SUCCESS` payment as `VERIFIED`.

---

### Room Management

#### GET `/api/warden/rooms`
#### GET `/api/warden/rooms/available`
#### PUT `/api/warden/rooms/{id}/status?status=UNDER_MAINTENANCE`
**status options:** `AVAILABLE`, `PARTIALLY_OCCUPIED`, `FULL`, `UNDER_MAINTENANCE`

---

### Reports

#### GET `/api/warden/reports/occupancy`
```json
{
  "data": {
    "totalRooms": 5,
    "totalBeds": 13,
    "occupiedBeds": 4,
    "availableBeds": 9,
    "occupancyPercent": "30.8%",
    "roomsByBlock": { "A": 3, "B": 2 }
  }
}
```

#### GET `/api/warden/reports/complaints`

---

## 4. Maintenance Staff Endpoints (`/api/maintenance`) — Role: MAINTENANCE_STAFF

### Task Lifecycle

#### GET `/api/maintenance/tasks/my`
Own assigned tasks only.

#### GET `/api/maintenance/tasks/{id}`

#### PUT `/api/maintenance/tasks/{id}/status`
Update task through the state machine.

**Acknowledge:**
```json
{ "status": "ACKNOWLEDGED" }
```

**Start work:**
```json
{
  "status": "IN_PROGRESS",
  "workNotes": "Faulty ballast identified. Replacing tube light."
}
```

**Parts needed:**
```json
{
  "status": "PARTS_NEEDED",
  "workNotes": "Need 40W tube light from stores. Estimated 1 day delay."
}
```

**Quality check:**
```json
{
  "status": "QUALITY_CHECK",
  "workNotes": "Light replaced and tested. Verified working.",
  "qualityCheckRemarks": "All fixtures operational."
}
```

**Complete:**
```json
{
  "status": "COMPLETED",
  "qualityCheckRemarks": "Warden inspection passed. Closing task."
}
```

**Valid state transitions:**
```
CREATED → ACKNOWLEDGED → IN_PROGRESS → QUALITY_CHECK → COMPLETED
                    ↘ PARTS_NEEDED ↗
                    ↘ PAUSED      ↗
QUALITY_CHECK → REOPENED → IN_PROGRESS
```

---

## 5. Admin Endpoints (`/api/admin`) — Role: ADMIN

### Room & Bed Setup

#### POST `/api/admin/rooms`
```json
{
  "roomNumber": "C-201",
  "block": "C",
  "floor": 2,
  "capacity": 2,
  "roomType": "DOUBLE"
}
```
**roomType options:** `SINGLE`, `DOUBLE`, `TRIPLE`

#### POST `/api/admin/rooms/{roomId}/beds`
```json
{ "bedLabel": "B1" }
```
Repeat for each bed. Capacity enforced — cannot add more beds than `capacity`.

#### GET `/api/admin/rooms`
#### GET `/api/admin/rooms/{id}`
#### PUT `/api/admin/rooms/{id}/status?status=AVAILABLE`

---

### Bus Pass Approval (Admin only)

#### GET `/api/admin/bus-pass`
#### GET `/api/admin/bus-pass/pending`

#### PUT `/api/admin/bus-pass/{id}/review`
```json
{
  "decision": "APPROVED",
  "remarks": "Route verified with transport office."
}
```
**Response:**
```json
{
  "data": {
    "id": 1,
    "status": "APPROVED",
    "passNumber": "BP-9A8B7C6D",
    "approvedByName": "System Administrator",
    "reviewedAt": "2025-06-03T10:00:00"
  }
}
```

**Reject:**
```json
{
  "decision": "REJECTED",
  "remarks": "Route BMTC-500C discontinued. Please apply for an alternative route."
}
```

---

### All-access Views

#### GET `/api/admin/applications`
#### GET `/api/admin/payments`
#### GET `/api/admin/complaints`
#### GET `/api/admin/tasks`

---

### Reports

#### GET `/api/admin/reports/occupancy`
#### GET `/api/admin/reports/fees?period=2025-Q1`
```json
{
  "data": {
    "totalPayments": 12,
    "successfulPayments": 10,
    "pendingPayments": 1,
    "failedPayments": 1,
    "totalCollected": 450000.00,
    "period": "2025-Q1",
    "paymentsByMethod": {
      "UPI": 6,
      "CARD": 3,
      "NET_BANKING": 1
    }
  }
}
```

#### GET `/api/admin/reports/complaints`
```json
{
  "data": {
    "total": 8,
    "byStatus": {
      "NEW": 2,
      "ASSIGNED": 1,
      "IN_PROGRESS": 2,
      "RESOLVED": 3
    },
    "byCategory": {
      "ELECTRICAL": 3,
      "PLUMBING": 2,
      "FURNITURE": 2,
      "CLEANLINESS": 1
    },
    "byPriority": {
      "LOW": 1,
      "MEDIUM": 3,
      "HIGH": 3,
      "URGENT": 1
    }
  }
}
```

#### GET `/api/admin/reports/maintenance`

---

## Error Response Format

All errors follow:
```json
{
  "success": false,
  "error": "Human-readable error message here"
}
```

| HTTP Status | Condition |
|-------------|-----------|
| 400         | Validation failed, bad payment method, invalid state transition |
| 401         | Invalid/expired JWT |
| 403         | Insufficient role permissions |
| 404         | Entity not found |
| 409         | Duplicate application / active bus pass exists |
| 500         | Unexpected server error |

---

## H2 Console (Dev Only)
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:hmsdb`
- Username: `sa` | Password: *(empty)*

