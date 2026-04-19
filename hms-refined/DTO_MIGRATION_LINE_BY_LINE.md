# DTO Migration - Detailed Line-by-Line Changes

## File-by-File Replacement Guide

This document provides specific search-and-replace patterns for each file, organized by location and line numbers.

---

## PHASE 1: SERVICE INTERFACES

### 1. BusPassService.java
**Path:** `src/main/java/com/hms/service/BusPassService.java`

**Import Changes (Lines 3-5):**
```
OLD: import com.hms.dto.request.BusPassApplicationRequest;
NEW: import com.hms.dto.request.BusPassApplicationRequestDTO;

OLD: import com.hms.dto.request.BusPassReviewRequest;
NEW: import com.hms.dto.request.BusPassReviewRequestDTO;

OLD: import com.hms.dto.response.BusPassResponse;
NEW: import com.hms.dto.response.BusPassResponseDTO;
```

**Method Signature Changes:**
- Line 9: `BusPassApplicationRequest` → `BusPassApplicationRequestDTO`
- Line 9: `BusPassResponse` → `BusPassResponseDTO`
- Line 17: `BusPassResponse` → `BusPassResponseDTO`
- Line 18: `BusPassResponse` → `BusPassResponseDTO`
- Line 19: `BusPassResponse` → `BusPassResponseDTO`
- Line 20: `BusPassResponse` → `BusPassResponseDTO`
- Line 21: `BusPassReviewRequest` → `BusPassReviewRequestDTO`
- Line 21: `BusPassResponse` → `BusPassResponseDTO`

---

### 2. ComplaintService.java
**Path:** `src/main/java/com/hms/service/ComplaintService.java`

**Import Changes (Lines 3-6):**
```
OLD: import com.hms.dto.request.AssignTaskRequest;
NEW: import com.hms.dto.request.AssignTaskRequestDTO;

OLD: import com.hms.dto.request.ValidateComplaintRequest;
NEW: import com.hms.dto.request.ValidateComplaintRequestDTO;

OLD: import com.hms.dto.response.ComplaintResponse;
NEW: import com.hms.dto.response.ComplaintResponseDTO;
```

**Method Signature Changes:**
- Line 22: `ValidateComplaintRequest` → `ValidateComplaintRequestDTO`
- Line 22: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 23: `AssignTaskRequest` → `AssignTaskRequestDTO`
- Line 23: `ComplaintResponse` → `ComplaintResponseDTO`
- Lines 10-21: All `ComplaintResponse` → `ComplaintResponseDTO`

---

### 3. FeeService.java
**Path:** `src/main/java/com/hms/service/FeeService.java`

**Import Changes (Lines 3-4):**
```
OLD: import com.hms.dto.request.InitiatePaymentRequest;
NEW: import com.hms.dto.request.InitiatePaymentRequestDTO;

OLD: import com.hms.dto.response.FeePaymentResponse;
NEW: import com.hms.dto.response.FeePaymentResponseDTO;
```

**Method Signature Changes:**
- Line 8: `InitiatePaymentRequest` → `InitiatePaymentRequestDTO`
- Line 8: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Lines 16-20: All `FeePaymentResponse` → `FeePaymentResponseDTO`

---

### 4. RoomService.java
**Path:** `src/main/java/com/hms/service/RoomService.java`

**Import Changes (Lines 3-6):**
```
OLD: import com.hms.dto.request.CreateBedRequest;
NEW: import com.hms.dto.request.CreateBedRequestDTO;

OLD: import com.hms.dto.request.CreateRoomRequest;
NEW: import com.hms.dto.request.CreateRoomRequestDTO;

OLD: import com.hms.dto.response.BedResponse;
NEW: import com.hms.dto.response.BedResponseDTO;

OLD: import com.hms.dto.response.RoomResponse;
NEW: import com.hms.dto.response.RoomResponseDTO;
```

**Method Signature Changes:**
- Line 10: `CreateRoomRequest` → `CreateRoomRequestDTO` & `RoomResponse` → `RoomResponseDTO`
- Line 11: `CreateBedRequest` → `CreateBedRequestDTO` & `BedResponse` → `BedResponseDTO`
- Lines 12-17: All `RoomResponse` → `RoomResponseDTO` & `BedResponse` → `BedResponseDTO`

---

### 5. NotificationService.java
**Path:** `src/main/java/com/hms/service/NotificationService.java`

**Import Changes (Line 3):**
```
OLD: import com.hms.dto.response.NotificationResponse;
NEW: import com.hms.dto.response.NotificationResponseDTO;
```

**Method Signature Changes:**
- Lines 7-8: All `NotificationResponse` → `NotificationResponseDTO`

---

### 6. MaintenanceTaskService.java
**Path:** `src/main/java/com/hms/service/MaintenanceTaskService.java`

**Import Changes (Lines 3-4):**
```
OLD: import com.hms.dto.request.UpdateTaskStatusRequest;
NEW: import com.hms.dto.request.UpdateTaskStatusRequestDTO;

OLD: import com.hms.dto.response.MaintenanceTaskResponse;
NEW: import com.hms.dto.response.MaintenanceTaskResponseDTO;
```

**Method Signature Changes:**
- Line 21: `UpdateTaskStatusRequest` → `UpdateTaskStatusRequestDTO`
- Line 21: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Lines 8-20: All `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`

---

## PHASE 2: SERVICE IMPLEMENTATIONS

### 7. ApplicationServiceImpl.java
**Path:** `src/main/java/com/hms/service/impl/ApplicationServiceImpl.java`

**Import Changes (Lines 3-5):**
```
OLD: import com.hms.dto.request.ApplicationReviewRequest;
NEW: import com.hms.dto.request.ApplicationReviewRequestDTO;

OLD: import com.hms.dto.request.HostelApplicationRequest;
NEW: import com.hms.dto.request.HostelApplicationRequestDTO;

OLD: import com.hms.dto.response.ApplicationResponse;
NEW: import com.hms.dto.response.ApplicationResponseDTO;
```

**Method Signature Changes:**
- Line 62: `HostelApplicationRequest req` → `HostelApplicationRequestDTO req`
- Line 62: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 100: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 115: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 122: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 134: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 143-144: `ApplicationReviewRequest req` → `ApplicationReviewRequestDTO req`
- Line 143: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 224: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 312: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 316: `ApplicationResponse.builder()` → `ApplicationResponseDTO.builder()`

---

### 8. BusPassServiceImpl.java
**Path:** `src/main/java/com/hms/service/impl/BusPassServiceImpl.java`

**Import Changes (Lines 3-5):**
```
OLD: import com.hms.dto.request.BusPassApplicationRequest;
NEW: import com.hms.dto.request.BusPassApplicationRequestDTO;

OLD: import com.hms.dto.request.BusPassReviewRequest;
NEW: import com.hms.dto.request.BusPassReviewRequestDTO;

OLD: import com.hms.dto.response.BusPassResponse;
NEW: import com.hms.dto.response.BusPassResponseDTO;
```

**Method Signature Changes:**
- Line 43: `BusPassApplicationRequest req` → `BusPassApplicationRequestDTO req`
- Line 43: `BusPassResponse` → `BusPassResponseDTO`
- Line 76: `BusPassResponse` → `BusPassResponseDTO`
- Line 91: `BusPassResponse` → `BusPassResponseDTO`
- Line 98: `BusPassResponse` → `BusPassResponseDTO`
- Line 104: `BusPassResponse` → `BusPassResponseDTO`
- Line 110: `BusPassReviewRequest req` → `BusPassReviewRequestDTO req`
- Line 110: `BusPassResponse` → `BusPassResponseDTO`
- Line 155: `BusPassResponse` → `BusPassResponseDTO`
- Line 169: `BusPassResponse` → `BusPassResponseDTO`
- Line 171: `BusPassResponse.builder()` → `BusPassResponseDTO.builder()`

---

### 9. ComplaintServiceImpl.java
**Path:** `src/main/java/com/hms/service/impl/ComplaintServiceImpl.java`

**Import Changes (Lines 3-6):**
```
OLD: import com.hms.dto.request.AssignTaskRequest;
NEW: import com.hms.dto.request.AssignTaskRequestDTO;

OLD: import com.hms.dto.request.ValidateComplaintRequest;
NEW: import com.hms.dto.request.ValidateComplaintRequestDTO;

OLD: import com.hms.dto.response.ComplaintResponse;
NEW: import com.hms.dto.response.ComplaintResponseDTO;
```

**Method Signature Changes:**
- Line 52: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 81: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 96: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 103: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 109: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 119-120: `ValidateComplaintRequest req` → `ValidateComplaintRequestDTO req`
- Line 119: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 173-174: `AssignTaskRequest req` → `AssignTaskRequestDTO req`
- Line 173: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 212: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 213: `ComplaintResponse.builder()` → `ComplaintResponseDTO.builder()`

---

### 10. FeeServiceImpl.java
**Path:** `src/main/java/com/hms/service/impl/FeeServiceImpl.java`

**Import Changes (Lines 4-5):**
```
OLD: import com.hms.dto.request.InitiatePaymentRequest;
NEW: import com.hms.dto.request.InitiatePaymentRequestDTO;

OLD: import com.hms.dto.response.FeePaymentResponse;
NEW: import com.hms.dto.response.FeePaymentResponseDTO;
```

**Method Signature Changes:**
- Line 65: `InitiatePaymentRequest req` → `InitiatePaymentRequestDTO req`
- Line 65: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 128: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 143: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 150: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 162: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 187: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 215: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 216: `FeePaymentResponse.builder()` → `FeePaymentResponseDTO.builder()`

---

### 11. RoomServiceImpl.java
**Path:** `src/main/java/com/hms/service/impl/RoomServiceImpl.java`

**Import Changes (Lines 3-6):**
```
OLD: import com.hms.dto.request.CreateBedRequest;
NEW: import com.hms.dto.request.CreateBedRequestDTO;

OLD: import com.hms.dto.request.CreateRoomRequest;
NEW: import com.hms.dto.request.CreateRoomRequestDTO;

OLD: import com.hms.dto.response.BedResponse;
NEW: import com.hms.dto.response.BedResponseDTO;

OLD: import com.hms.dto.response.RoomResponse;
NEW: import com.hms.dto.response.RoomResponseDTO;
```

**Method Signature Changes:**
- Line 36: `CreateRoomRequest req` → `CreateRoomRequestDTO req`
- Line 36: `RoomResponse` → `RoomResponseDTO`
- Line 54: `CreateBedRequest req` → `CreateBedRequestDTO req`
- Line 54: `BedResponse` → `BedResponseDTO`
- Line 71: `RoomResponse` → `RoomResponseDTO`
- Line 76: `RoomResponse` → `RoomResponseDTO`
- Line 81: `RoomResponse` → `RoomResponseDTO`
- Line 87: `RoomResponse` → `RoomResponseDTO`
- Line 101: `RoomResponse` → `RoomResponseDTO`
- Line 108: `RoomResponse` → `RoomResponseDTO`
- Line 109: `BedResponse` → `BedResponseDTO`
- Line 111: `RoomResponse.builder()` → `RoomResponseDTO.builder()`
- Line 124: `BedResponse` → `BedResponseDTO`
- Line 127: `BedResponse.builder()` → `BedResponseDTO.builder()`

---

### 12. NotificationServiceImpl.java
**Path:** `src/main/java/com/hms/service/impl/NotificationServiceImpl.java`

**Import Changes (Line 3):**
```
OLD: import com.hms.dto.response.NotificationResponse;
NEW: import com.hms.dto.response.NotificationResponseDTO;
```

**Method Signature Changes:**
- Line 26: `NotificationResponse` → `NotificationResponseDTO`
- Line 33: `NotificationResponse` → `NotificationResponseDTO`
- Line 66: `NotificationResponse` → `NotificationResponseDTO`
- Line 67: `NotificationResponse.builder()` → `NotificationResponseDTO.builder()`

---

### 13. MaintenanceTaskServiceImpl.java
**Path:** `src/main/java/com/hms/service/impl/MaintenanceTaskServiceImpl.java`

**Import Changes (Lines 3-4):**
```
OLD: import com.hms.dto.request.UpdateTaskStatusRequest;
NEW: import com.hms.dto.request.UpdateTaskStatusRequestDTO;

OLD: import com.hms.dto.response.MaintenanceTaskResponse;
NEW: import com.hms.dto.response.MaintenanceTaskResponseDTO;
```

**Method Signature Changes:**
- Line 64: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 69: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 85: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 93: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 104: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 119-120: `UpdateTaskStatusRequest req` → `UpdateTaskStatusRequestDTO req`
- Line 119: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 219: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 221: `MaintenanceTaskResponse.builder()` → `MaintenanceTaskResponseDTO.builder()`

---

## PHASE 3: CONTROLLERS

### 14. StudentController.java
**Path:** `src/main/java/com/hms/controller/StudentController.java`

**Import Changes (Lines 1-4):**
```
Find/Replace in import section:
OLD: import com.hms.dto.request.HostelApplicationRequest;
NEW: import com.hms.dto.request.HostelApplicationRequestDTO;

OLD: import com.hms.dto.request.InitiatePaymentRequest;
NEW: import com.hms.dto.request.InitiatePaymentRequestDTO;

OLD: import com.hms.dto.request.BusPassApplicationRequest;
NEW: import com.hms.dto.request.BusPassApplicationRequestDTO;

OLD: import com.hms.dto.response.ApplicationResponse;
NEW: import com.hms.dto.response.ApplicationResponseDTO;

OLD: import com.hms.dto.response.FeePaymentResponse;
NEW: import com.hms.dto.response.FeePaymentResponseDTO;

OLD: import com.hms.dto.response.ComplaintResponse;
NEW: import com.hms.dto.response.ComplaintResponseDTO;

OLD: import com.hms.dto.response.BusPassResponse;
NEW: import com.hms.dto.response.BusPassResponseDTO;

OLD: import com.hms.dto.response.NotificationResponse;
NEW: import com.hms.dto.response.NotificationResponseDTO;
```

**Method Signature Changes:**
- Line 44: `HostelApplicationRequest req` → `HostelApplicationRequestDTO req`
- Line 43: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 53: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 60: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 76: `InitiatePaymentRequest req` → `InitiatePaymentRequestDTO req`
- Line 75: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 85: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 91: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 100: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 110: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 117: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 127: `BusPassApplicationRequest req` → `BusPassApplicationRequestDTO req`
- Line 126: `BusPassResponse` → `BusPassResponseDTO`
- Line 136: `BusPassResponse` → `BusPassResponseDTO`
- Line 143: `BusPassResponse` → `BusPassResponseDTO`
- Line 151: `BusPassResponse` → `BusPassResponseDTO`
- Line 162: `NotificationResponse` → `NotificationResponseDTO`

---

### 15. AdminController.java
**Path:** `src/main/java/com/hms/controller/AdminController.java`

**Import Changes (Lines 1-4):**
```
OLD: import com.hms.dto.request.CreateRoomRequest;
NEW: import com.hms.dto.request.CreateRoomRequestDTO;

OLD: import com.hms.dto.request.CreateBedRequest;
NEW: import com.hms.dto.request.CreateBedRequestDTO;

OLD: import com.hms.dto.request.BusPassReviewRequest;
NEW: import com.hms.dto.request.BusPassReviewRequestDTO;

OLD: import com.hms.dto.response.RoomResponse;
NEW: import com.hms.dto.response.RoomResponseDTO;

OLD: import com.hms.dto.response.BedResponse;
NEW: import com.hms.dto.response.BedResponseDTO;

OLD: import com.hms.dto.response.BusPassResponse;
NEW: import com.hms.dto.response.BusPassResponseDTO;

OLD: import com.hms.dto.response.ApplicationResponse;
NEW: import com.hms.dto.response.ApplicationResponseDTO;

OLD: import com.hms.dto.response.FeePaymentResponse;
NEW: import com.hms.dto.response.FeePaymentResponseDTO;

OLD: import com.hms.dto.response.ComplaintResponse;
NEW: import com.hms.dto.response.ComplaintResponseDTO;

OLD: import com.hms.dto.response.MaintenanceTaskResponse;
NEW: import com.hms.dto.response.MaintenanceTaskResponseDTO;
```

**Method Signature Changes:**
- Line 47: `CreateRoomRequest req` → `CreateRoomRequestDTO req`
- Line 46: `RoomResponse` → `RoomResponseDTO`
- Line 59: `CreateBedRequest req` → `CreateBedRequestDTO req`
- Line 57: `BedResponse` → `BedResponseDTO`
- Line 66: `RoomResponse` → `RoomResponseDTO`
- Line 72: `RoomResponse` → `RoomResponseDTO`
- Line 88: `BusPassResponse` → `BusPassResponseDTO`
- Line 94: `BusPassResponse` → `BusPassResponseDTO`
- Line 105: `BusPassReviewRequest req` → `BusPassReviewRequestDTO req`
- Line 103: `BusPassResponse` → `BusPassResponseDTO`
- Line 116: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 124: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 132: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 138: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`

---

### 16. WardenController.java
**Path:** `src/main/java/com/hms/controller/WardenController.java`

**Import Changes (Lines 1-4):**
```
OLD: import com.hms.dto.request.ApplicationReviewRequest;
NEW: import com.hms.dto.request.ApplicationReviewRequestDTO;

OLD: import com.hms.dto.request.ValidateComplaintRequest;
NEW: import com.hms.dto.request.ValidateComplaintRequestDTO;

OLD: import com.hms.dto.request.AssignTaskRequest;
NEW: import com.hms.dto.request.AssignTaskRequestDTO;

OLD: import com.hms.dto.response.ApplicationResponse;
NEW: import com.hms.dto.response.ApplicationResponseDTO;

OLD: import com.hms.dto.response.ComplaintResponse;
NEW: import com.hms.dto.response.ComplaintResponseDTO;

OLD: import com.hms.dto.response.FeePaymentResponse;
NEW: import com.hms.dto.response.FeePaymentResponseDTO;

OLD: import com.hms.dto.response.RoomResponse;
NEW: import com.hms.dto.response.RoomResponseDTO;

OLD: import com.hms.dto.response.NotificationResponse;
NEW: import com.hms.dto.response.NotificationResponseDTO;
```

**Method Signature Changes:**
- Line 46: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 52: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 63: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 65: `ApplicationReviewRequest req` → `ApplicationReviewRequestDTO req`
- Line 77: `ApplicationResponse` → `ApplicationResponseDTO`
- Line 91: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 97: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 105: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 107: `ValidateComplaintRequest req` → `ValidateComplaintRequestDTO req`
- Line 116: `ComplaintResponse` → `ComplaintResponseDTO`
- Line 118: `AssignTaskRequest req` → `AssignTaskRequestDTO req`
- Line 129: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 135: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Line 146: `RoomResponse` → `RoomResponseDTO`
- Line 152: `RoomResponse` → `RoomResponseDTO`
- Line 168: `NotificationResponse` → `NotificationResponseDTO`

---

### 17. MaintenanceController.java
**Path:** `src/main/java/com/hms/controller/MaintenanceController.java`

**Import Changes (Line 3):**
```
OLD: import com.hms.dto.request.UpdateTaskStatusRequest;
NEW: import com.hms.dto.request.UpdateTaskStatusRequestDTO;
```

**Also Add/Update Response Imports:**
```
OLD: import com.hms.dto.response.MaintenanceTaskResponse;
NEW: import com.hms.dto.response.MaintenanceTaskResponseDTO;

OLD: import com.hms.dto.response.NotificationResponse;
NEW: import com.hms.dto.response.NotificationResponseDTO;
```

**Method Signature Changes:**
- Line 34: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 41: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 47: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 63: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 77: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Line 79: `UpdateTaskStatusRequest req` → `UpdateTaskStatusRequestDTO req`
- Line 88: `NotificationResponse` → `NotificationResponseDTO`

---

## PHASE 4: TEST FILES

### 18. AllocationServiceTest.java
**Path:** `src/test/java/com/hms/service/AllocationServiceTest.java`

**Import Changes (Lines 3-5):**
```
OLD: import com.hms.dto.request.ApplicationReviewRequest;
NEW: import com.hms.dto.request.ApplicationReviewRequestDTO;

OLD: import com.hms.dto.request.HostelApplicationRequest;
NEW: import com.hms.dto.request.HostelApplicationRequestDTO;

OLD: import com.hms.dto.response.ApplicationResponse;
NEW: import com.hms.dto.response.ApplicationResponseDTO;
```

**Method Signature Changes:**
- Line 214: `HostelApplicationRequest req = new HostelApplicationRequest()` → `HostelApplicationRequestDTO req = new HostelApplicationRequestDTO()`
- Line 255: `ApplicationResponse response =` → `ApplicationResponseDTO response =`

---

### 19. BusPassServiceTest.java
**Path:** `src/test/java/com/hms/service/BusPassServiceTest.java`

**Import Changes (Lines 3-4):**
```
OLD: import com.hms.dto.request.BusPassApplicationRequest;
NEW: import com.hms.dto.request.BusPassApplicationRequestDTO;

OLD: import com.hms.dto.request.BusPassReviewRequest;
NEW: import com.hms.dto.request.BusPassReviewRequestDTO;
```

**Variable Declaration Changes:**
- Line 102: `BusPassApplicationRequest req = makeRequest()` → `BusPassApplicationRequestDTO req = makeRequest()`
- Line 120: `BusPassApplicationRequest req = makeRequest()` → `BusPassApplicationRequestDTO req = makeRequest()`
- Line 137: `BusPassReviewRequest req = new BusPassReviewRequest()` → `BusPassReviewRequestDTO req = new BusPassReviewRequestDTO()`
- Line 159: `BusPassReviewRequest req = new BusPassReviewRequest()` → `BusPassReviewRequestDTO req = new BusPassReviewRequestDTO()`
- Line 178: `BusPassReviewRequest req = new BusPassReviewRequest()` → `BusPassReviewRequestDTO req = new BusPassReviewRequestDTO()`
- Line 214: `private BusPassApplicationRequest makeRequest()` → `private BusPassApplicationRequestDTO makeRequest()`
- Line 215: `BusPassApplicationRequest req = new BusPassApplicationRequest()` → `BusPassApplicationRequestDTO req = new BusPassApplicationRequestDTO()`

---

### 20. ComplaintLifecycleTest.java
**Path:** `src/test/java/com/hms/service/ComplaintLifecycleTest.java`

**Import Changes (Lines 3-6):**
```
OLD: import com.hms.dto.request.AssignTaskRequest;
NEW: import com.hms.dto.request.AssignTaskRequestDTO;

OLD: import com.hms.dto.request.UpdateTaskStatusRequest;
NEW: import com.hms.dto.request.UpdateTaskStatusRequestDTO;

OLD: import com.hms.dto.request.ValidateComplaintRequest;
NEW: import com.hms.dto.request.ValidateComplaintRequestDTO;
```

**Variable Declaration Changes:**
- Line 139: `ValidateComplaintRequest req = new ValidateComplaintRequest()` → `ValidateComplaintRequestDTO req = new ValidateComplaintRequestDTO()`
- Line 153: `AssignTaskRequest req = new AssignTaskRequest()` → `AssignTaskRequestDTO req = new AssignTaskRequestDTO()`
- Line 169: `ValidateComplaintRequest req = new ValidateComplaintRequest()` → `ValidateComplaintRequestDTO req = new ValidateComplaintRequestDTO()`
- Line 187: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()` → `UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO()`
- Line 202: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()` → `UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO()`
- Line 214: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()` → `UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO()`
- Line 229: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()` → `UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO()`
- Line 247: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()` → `UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO()`
- Line 267: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()` → `UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO()`

---

## Summary Statistics

- **Total Replacements Required:** 18 unique DTOs
- **Total Files to Update:** 20 files
- **Total Line Changes:** ~200+ individual replacements
- **Estimated Time (Manual):** 1-2 hours
- **Estimated Time (Automated):** 5-10 minutes

## Recommended Approach

1. **Use Find & Replace (Ctrl+H in VS Code)**
2. **Enable "Match Whole Word" and "Match Case"**
3. **Process by phase (Interfaces → Implementations → Controllers → Tests)**
4. **Verify after each phase by running compiler**

