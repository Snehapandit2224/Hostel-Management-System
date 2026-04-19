# DTO Migration Plan - Complete Analysis

## Overview
The project has new DTOs with "DTO" suffix that need to replace the old DTOs (without suffix). This document provides a comprehensive file-by-file mapping of all changes needed.

---

## 1. CONTROLLER FILES

### StudentController.java
**Location:** `src/main/java/com/hms/controller/StudentController.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.HostelApplicationRequest;
import com.hms.dto.request.InitiatePaymentRequest;
import com.hms.dto.request.BusPassApplicationRequest;
import com.hms.dto.response.ApplicationResponse;
import com.hms.dto.response.FeePaymentResponse;
import com.hms.dto.response.ComplaintResponse;
import com.hms.dto.response.BusPassResponse;
import com.hms.dto.response.NotificationResponse;
```

**Old DTO Usages (Method Signatures & Parameters):**
- Line 44: `HostelApplicationRequest req` → Parameter type
- Line 43: `ApplicationResponse` → Return type in ResponseEntity
- Line 53: `List<ApplicationResponse>` → Return type
- Line 60: `ApplicationResponse` → Return type
- Line 75-76: `InitiatePaymentRequest req` → Parameter type
- Line 75: `FeePaymentResponse` → Return type
- Line 85: `List<FeePaymentResponse>` → Return type
- Line 91: `FeePaymentResponse` → Return type
- Line 100: `ComplaintResponse` → Return type
- Line 110: `List<ComplaintResponse>` → Return type
- Line 117: `ComplaintResponse` → Return type
- Line 126-127: `BusPassApplicationRequest req` → Parameter type
- Line 126: `BusPassResponse` → Return type
- Line 136: `List<BusPassResponse>` → Return type
- Line 143: `BusPassResponse` → Return type
- Line 151: `BusPassResponse` → Return type
- Line 162: `List<NotificationResponse>` → Return type

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `HostelApplicationRequest` | `HostelApplicationRequestDTO` |
| `InitiatePaymentRequest` | `InitiatePaymentRequestDTO` |
| `BusPassApplicationRequest` | `BusPassApplicationRequestDTO` |
| `ApplicationResponse` | `ApplicationResponseDTO` |
| `FeePaymentResponse` | `FeePaymentResponseDTO` |
| `ComplaintResponse` | `ComplaintResponseDTO` |
| `BusPassResponse` | `BusPassResponseDTO` |
| `NotificationResponse` | `NotificationResponseDTO` |

---

### AdminController.java
**Location:** `src/main/java/com/hms/controller/AdminController.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.CreateRoomRequest;
import com.hms.dto.request.CreateBedRequest;
import com.hms.dto.request.BusPassReviewRequest;
import com.hms.dto.response.RoomResponse;
import com.hms.dto.response.BedResponse;
import com.hms.dto.response.BusPassResponse;
import com.hms.dto.response.ApplicationResponse;
import com.hms.dto.response.FeePaymentResponse;
import com.hms.dto.response.ComplaintResponse;
import com.hms.dto.response.MaintenanceTaskResponse;
```

**Old DTO Usages (Method Signatures & Parameters):**
- Line 46-47: `CreateRoomRequest req` → Parameter type
- Line 46: `RoomResponse` → Return type
- Line 57-59: `CreateBedRequest req` → Parameter type
- Line 57: `BedResponse` → Return type
- Line 66: `List<RoomResponse>` → Return type
- Line 72: `RoomResponse` → Return type
- Line 88: `List<BusPassResponse>` → Return type
- Line 94: `List<BusPassResponse>` → Return type
- Line 103-105: `BusPassReviewRequest req` → Parameter type
- Line 103: `BusPassResponse` → Return type
- Line 116: `List<ApplicationResponse>` → Return type
- Line 124: `List<FeePaymentResponse>` → Return type
- Line 132: `List<ComplaintResponse>` → Return type
- Line 138: `List<MaintenanceTaskResponse>` → Return type

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `CreateRoomRequest` | `CreateRoomRequestDTO` |
| `CreateBedRequest` | `CreateBedRequestDTO` |
| `BusPassReviewRequest` | `BusPassReviewRequestDTO` |
| `RoomResponse` | `RoomResponseDTO` |
| `BedResponse` | `BedResponseDTO` |
| `BusPassResponse` | `BusPassResponseDTO` |
| `ApplicationResponse` | `ApplicationResponseDTO` |
| `FeePaymentResponse` | `FeePaymentResponseDTO` |
| `ComplaintResponse` | `ComplaintResponseDTO` |
| `MaintenanceTaskResponse` | `MaintenanceTaskResponseDTO` |

---

### WardenController.java
**Location:** `src/main/java/com/hms/controller/WardenController.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.ApplicationReviewRequest;
import com.hms.dto.request.ValidateComplaintRequest;
import com.hms.dto.request.AssignTaskRequest;
import com.hms.dto.response.ApplicationResponse;
import com.hms.dto.response.ComplaintResponse;
import com.hms.dto.response.FeePaymentResponse;
import com.hms.dto.response.RoomResponse;
import com.hms.dto.response.NotificationResponse;
```

**Old DTO Usages (Method Signatures & Parameters):**
- Line 46: `List<ApplicationResponse>` → Return type
- Line 52: `List<ApplicationResponse>` → Return type
- Line 63: `ApplicationResponse` → Return type
- Line 65: `ApplicationReviewRequest req` → Parameter type
- Line 77: `ApplicationResponse` → Return type
- Line 91: `List<ComplaintResponse>` → Return type
- Line 97: `List<ComplaintResponse>` → Return type
- Line 105: `ComplaintResponse` → Return type
- Line 107: `ValidateComplaintRequest req` → Parameter type
- Line 116: `ComplaintResponse` → Return type
- Line 118: `AssignTaskRequest req` → Parameter type
- Line 129: `List<FeePaymentResponse>` → Return type
- Line 135: `FeePaymentResponse` → Return type
- Line 146: `List<RoomResponse>` → Return type
- Line 152: `List<RoomResponse>` → Return type
- Line 168: `List<NotificationResponse>` → Return type

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `ApplicationReviewRequest` | `ApplicationReviewRequestDTO` |
| `ValidateComplaintRequest` | `ValidateComplaintRequestDTO` |
| `AssignTaskRequest` | `AssignTaskRequestDTO` |
| `ApplicationResponse` | `ApplicationResponseDTO` |
| `ComplaintResponse` | `ComplaintResponseDTO` |
| `FeePaymentResponse` | `FeePaymentResponseDTO` |
| `RoomResponse` | `RoomResponseDTO` |
| `NotificationResponse` | `NotificationResponseDTO` |

---

### MaintenanceController.java
**Location:** `src/main/java/com/hms/controller/MaintenanceController.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.UpdateTaskStatusRequest;
import com.hms.dto.response.MaintenanceTaskResponse;
import com.hms.dto.response.NotificationResponse;
```

**Old DTO Usages (Method Signatures & Parameters):**
- Line 34: `List<MaintenanceTaskResponse>` → Return type
- Line 41: `List<MaintenanceTaskResponse>` → Return type
- Line 47: `MaintenanceTaskResponse` → Return type
- Line 63: `List<MaintenanceTaskResponse>` → Return type
- Line 77: `MaintenanceTaskResponse` → Return type
- Line 79: `UpdateTaskStatusRequest req` → Parameter type
- Line 88: `List<NotificationResponse>` → Return type

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `UpdateTaskStatusRequest` | `UpdateTaskStatusRequestDTO` |
| `MaintenanceTaskResponse` | `MaintenanceTaskResponseDTO` |
| `NotificationResponse` | `NotificationResponseDTO` |

---

## 2. SERVICE INTERFACE FILES

### ApplicationService.java
**Location:** `src/main/java/com/hms/service/ApplicationService.java`

**Status:** ⚠️ ALREADY USING NEW DTOs (ApplicationResponseDTO, HostelApplicationRequestDTO, ApplicationReviewRequestDTO)
- **No changes needed** - Already migrated to new DTOs

### BusPassService.java
**Location:** `src/main/java/com/hms/service/BusPassService.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.BusPassApplicationRequest;
import com.hms.dto.request.BusPassReviewRequest;
import com.hms.dto.response.BusPassResponse;
```

**Old DTO Usages (Method Signatures):**
- Line 9: `BusPassApplicationRequest request` → Parameter
- Line 14: `BusPassResponse` → Return type (doc comment)
- Line 17: `BusPassResponse` → Return type
- Line 18: `List<BusPassResponse>` → Return type
- Line 19: `List<BusPassResponse>` → Return type
- Line 20: `List<BusPassResponse>` → Return type
- Line 21: `BusPassReviewRequest req` → Parameter

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `BusPassApplicationRequest` | `BusPassApplicationRequestDTO` |
| `BusPassReviewRequest` | `BusPassReviewRequestDTO` |
| `BusPassResponse` | `BusPassResponseDTO` |

---

### ComplaintService.java
**Location:** `src/main/java/com/hms/service/ComplaintService.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.AssignTaskRequest;
import com.hms.dto.request.ValidateComplaintRequest;
import com.hms.dto.response.ComplaintResponse;
```

**Old DTO Usages (Method Signatures):**
- Line 10: `ComplaintResponse` → Return type (doc comment refers to it)
- Line 18: `ComplaintResponse` → Return type (doc comment)
- Line 19: `List<ComplaintResponse>` → Return type
- Line 20: `List<ComplaintResponse>` → Return type
- Line 21: `List<ComplaintResponse>` → Return type
- Line 22: `ComplaintResponse` + `ValidateComplaintRequest req` → Return type & Parameter
- Line 23: `ComplaintResponse` + `AssignTaskRequest req` → Return type & Parameter

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `AssignTaskRequest` | `AssignTaskRequestDTO` |
| `ValidateComplaintRequest` | `ValidateComplaintRequestDTO` |
| `ComplaintResponse` | `ComplaintResponseDTO` |

---

### FeeService.java
**Location:** `src/main/java/com/hms/service/FeeService.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.InitiatePaymentRequest;
import com.hms.dto.response.FeePaymentResponse;
```

**Old DTO Usages (Method Signatures):**
- Line 8: `InitiatePaymentRequest request` → Parameter
- Line 13: `FeePaymentResponse` → Return type (doc comment)
- Line 16: `FeePaymentResponse` → Return type
- Line 17: `List<FeePaymentResponse>` → Return type
- Line 18: `List<FeePaymentResponse>` → Return type
- Line 19: `FeePaymentResponse` → Return type
- Line 20: `List<FeePaymentResponse>` → Return type

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `InitiatePaymentRequest` | `InitiatePaymentRequestDTO` |
| `FeePaymentResponse` | `FeePaymentResponseDTO` |

---

### RoomService.java
**Location:** `src/main/java/com/hms/service/RoomService.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.CreateBedRequest;
import com.hms.dto.request.CreateRoomRequest;
import com.hms.dto.response.BedResponse;
import com.hms.dto.response.RoomResponse;
```

**Old DTO Usages (Method Signatures):**
- Line 10: `CreateRoomRequest request` → Parameter
- Line 10: `RoomResponse` → Return type
- Line 11: `CreateBedRequest request` → Parameter
- Line 11: `BedResponse` → Return type
- Line 12: `RoomResponse` → Return type
- Line 13: `List<RoomResponse>` → Return type
- Line 14: `List<RoomResponse>` → Return type
- Line 15: `List<RoomResponse>` → Return type
- Line 17: `RoomResponse` → Return type

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `CreateBedRequest` | `CreateBedRequestDTO` |
| `CreateRoomRequest` | `CreateRoomRequestDTO` |
| `BedResponse` | `BedResponseDTO` |
| `RoomResponse` | `RoomResponseDTO` |

---

### NotificationService.java
**Location:** `src/main/java/com/hms/service/NotificationService.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.response.NotificationResponse;
```

**Old DTO Usages (Method Signatures):**
- Line 7: `List<NotificationResponse>` → Return type
- Line 8: `List<NotificationResponse>` → Return type

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `NotificationResponse` | `NotificationResponseDTO` |

---

### MaintenanceTaskService.java
**Location:** `src/main/java/com/hms/service/MaintenanceTaskService.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.UpdateTaskStatusRequest;
import com.hms.dto.response.MaintenanceTaskResponse;
```

**Old DTO Usages (Method Signatures):**
- Line 8: `MaintenanceTaskResponse` → Return type
- Line 14: `MaintenanceTaskResponse` → Return type (doc comment)
- Line 17: `MaintenanceTaskResponse` → Return type
- Line 18: `List<MaintenanceTaskResponse>` → Return type
- Line 19: `List<MaintenanceTaskResponse>` → Return type
- Line 20: `List<MaintenanceTaskResponse>` → Return type
- Line 21: `UpdateTaskStatusRequest req` → Parameter
- Line 21: `MaintenanceTaskResponse` → Return type

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `UpdateTaskStatusRequest` | `UpdateTaskStatusRequestDTO` |
| `MaintenanceTaskResponse` | `MaintenanceTaskResponseDTO` |

---

## 3. SERVICE IMPLEMENTATION FILES

### ApplicationServiceImpl.java
**Location:** `src/main/java/com/hms/service/impl/ApplicationServiceImpl.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.ApplicationReviewRequest;
import com.hms.dto.request.HostelApplicationRequest;
import com.hms.dto.response.ApplicationResponse;
```

**Old DTO Usages:**
- Line 62: `ApplicationResponse submitApplication(String username, HostelApplicationRequest req)`
- Line 100: `public ApplicationResponse getApplicationById(Long id, String studentUsername)`
- Line 115: `public List<ApplicationResponse> getMyApplications(String username)`
- Line 122: `public List<ApplicationResponse> getApplicationsByStatus(String status)`
- Line 134: `public List<ApplicationResponse> getAllApplications()`
- Line 143-144: `public ApplicationResponse reviewApplication(Long id, String wardenUsername, ApplicationReviewRequest req)`
- Line 224: `public ApplicationResponse allocateRoomAndBed(...)`
- Line 312-316: `private ApplicationResponse toResponse(HostelApplication a)` + `return ApplicationResponse.builder()`

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `ApplicationReviewRequest` | `ApplicationReviewRequestDTO` |
| `HostelApplicationRequest` | `HostelApplicationRequestDTO` |
| `ApplicationResponse` | `ApplicationResponseDTO` |

---

### BusPassServiceImpl.java
**Location:** `src/main/java/com/hms/service/impl/BusPassServiceImpl.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.BusPassApplicationRequest;
import com.hms.dto.request.BusPassReviewRequest;
import com.hms.dto.response.BusPassResponse;
```

**Old DTO Usages:**
- Line 43: `public BusPassResponse applyForBusPass(String username, BusPassApplicationRequest req)`
- Line 76: `public BusPassResponse getById(Long id, String studentUsername)`
- Line 91: `public List<BusPassResponse> getMyBusPasses(String username)`
- Line 98: `public List<BusPassResponse> getPassesByStatus(String status)`
- Line 104: `public List<BusPassResponse> getAllPasses()`
- Line 110: `public BusPassResponse reviewBusPass(Long id, String adminUsername, BusPassReviewRequest req)`
- Line 155: `public BusPassResponse cancelBusPass(Long id, String username)`
- Line 169-171: `private BusPassResponse toResponse(BusPass b)` + `return BusPassResponse.builder()`

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `BusPassApplicationRequest` | `BusPassApplicationRequestDTO` |
| `BusPassReviewRequest` | `BusPassReviewRequestDTO` |
| `BusPassResponse` | `BusPassResponseDTO` |

---

### ComplaintServiceImpl.java
**Location:** `src/main/java/com/hms/service/impl/ComplaintServiceImpl.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.AssignTaskRequest;
import com.hms.dto.request.ValidateComplaintRequest;
import com.hms.dto.response.ComplaintResponse;
```

**Old DTO Usages:**
- Line 52: `public ComplaintResponse raiseComplaint(String username, ComplaintRequest req)`
- Line 81: `public ComplaintResponse getComplaintById(Long id, String studentUsername)`
- Line 96: `public List<ComplaintResponse> getMyComplaints(String username)`
- Line 103: `public List<ComplaintResponse> getComplaintsByStatus(String status)`
- Line 109: `public List<ComplaintResponse> getAllComplaints()`
- Line 119-120: `public ComplaintResponse validateComplaint(Long id, String wardenUsername, ValidateComplaintRequest req)`
- Line 173-174: `public ComplaintResponse assignToStaff(Long complaintId, String wardenUsername, AssignTaskRequest req)`
- Line 212-213: `private ComplaintResponse toResponse(Complaint c)` + `return ComplaintResponse.builder()`

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `AssignTaskRequest` | `AssignTaskRequestDTO` |
| `ValidateComplaintRequest` | `ValidateComplaintRequestDTO` |
| `ComplaintResponse` | `ComplaintResponseDTO` |

---

### FeeServiceImpl.java
**Location:** `src/main/java/com/hms/service/impl/FeeServiceImpl.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.InitiatePaymentRequest;
import com.hms.dto.response.FeePaymentResponse;
```

**Old DTO Usages:**
- Line 65: `public FeePaymentResponse initiatePayment(String username, InitiatePaymentRequest req)`
- Line 128: `public FeePaymentResponse getPaymentById(Long id, String studentUsername)`
- Line 143: `public List<FeePaymentResponse> getMyPayments(String username)`
- Line 150: `public List<FeePaymentResponse> getPaymentsByStatus(String status)`
- Line 162: `public FeePaymentResponse verifyPayment(Long id, String wardenUsername)`
- Line 187: `public List<FeePaymentResponse> getAllPayments()`
- Line 215-216: `private FeePaymentResponse toResponse(FeePayment f)` + `return FeePaymentResponse.builder()`

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `InitiatePaymentRequest` | `InitiatePaymentRequestDTO` |
| `FeePaymentResponse` | `FeePaymentResponseDTO` |

---

### RoomServiceImpl.java
**Location:** `src/main/java/com/hms/service/impl/RoomServiceImpl.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.CreateBedRequest;
import com.hms.dto.request.CreateRoomRequest;
import com.hms.dto.response.BedResponse;
import com.hms.dto.response.RoomResponse;
```

**Old DTO Usages:**
- Line 36: `public RoomResponse createRoom(CreateRoomRequest req)`
- Line 49: `return toRoomResponse(saved)`
- Line 54: `public BedResponse addBed(Long roomId, CreateBedRequest req)`
- Line 67: `return toBedResponse(saved)`
- Line 71: `public RoomResponse getRoomById(Long id)`
- Line 72: `return toRoomResponse(getRoom(id))`
- Line 76: `public List<RoomResponse> getAllRooms()`
- Line 77: `.map(this::toRoomResponse).collect(...)`
- Line 81: `public List<RoomResponse> getRoomsWithAvailableBeds()`
- Line 83: `.map(this::toRoomResponse).collect(...)`
- Line 87: `public List<RoomResponse> getRoomsByBlock(String block)`
- Line 89: `.map(this::toRoomResponse).collect(...)`
- Line 101: `public RoomResponse getRoomByNumber(String roomNumber)`
- Line 102: `return toRoomResponse(...)`
- Line 108-111: `public RoomResponse toRoomResponse(Room r)` + `List<BedResponse> bedResponses` + `return RoomResponse.builder()`
- Line 124-127: `public BedResponse toBedResponse(Bed b)` + `return BedResponse.builder()`

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `CreateBedRequest` | `CreateBedRequestDTO` |
| `CreateRoomRequest` | `CreateRoomRequestDTO` |
| `BedResponse` | `BedResponseDTO` |
| `RoomResponse` | `RoomResponseDTO` |

---

### NotificationServiceImpl.java
**Location:** `src/main/java/com/hms/service/impl/NotificationServiceImpl.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.response.NotificationResponse;
```

**Old DTO Usages:**
- Line 26: `public List<NotificationResponse> getMyNotifications(String username)`
- Line 33: `public List<NotificationResponse> getUnreadNotifications(String username)`
- Line 66-67: `private NotificationResponse toResponse(Notification n)` + `return NotificationResponse.builder()`

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `NotificationResponse` | `NotificationResponseDTO` |

---

### MaintenanceTaskServiceImpl.java
**Location:** `src/main/java/com/hms/service/impl/MaintenanceTaskServiceImpl.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.UpdateTaskStatusRequest;
import com.hms.dto.response.MaintenanceTaskResponse;
```

**Old DTO Usages:**
- Line 64: `public MaintenanceTaskResponse getTaskById(Long id)`
- Line 69: `public MaintenanceTaskResponse getTaskByIdForStaff(Long id, String staffUsername)`
- Line 85: `public List<MaintenanceTaskResponse> getMyTasks(String username)`
- Line 93: `public List<MaintenanceTaskResponse> getTasksByStatus(String status)`
- Line 104: `public List<MaintenanceTaskResponse> getAllTasks()`
- Line 119-120: `public MaintenanceTaskResponse updateTaskStatus(Long id, String staffUsername, UpdateTaskStatusRequest req)`
- Line 219-221: `private MaintenanceTaskResponse toResponse(MaintenanceTask t)` + `return MaintenanceTaskResponse.builder()`

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `UpdateTaskStatusRequest` | `UpdateTaskStatusRequestDTO` |
| `MaintenanceTaskResponse` | `MaintenanceTaskResponseDTO` |

---

## 4. TEST FILES

### AllocationServiceTest.java
**Location:** `src/test/java/com/hms/service/AllocationServiceTest.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.ApplicationReviewRequest;
import com.hms.dto.request.HostelApplicationRequest;
import com.hms.dto.response.ApplicationResponse;
```

**Old DTO Usages:**
- Line 214: `HostelApplicationRequest req = new HostelApplicationRequest()`
- Line 255: `ApplicationResponse response = applicationService.allocateRoomAndBed(...)`

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `ApplicationReviewRequest` | `ApplicationReviewRequestDTO` |
| `HostelApplicationRequest` | `HostelApplicationRequestDTO` |
| `ApplicationResponse` | `ApplicationResponseDTO` |

---

### BusPassServiceTest.java
**Location:** `src/test/java/com/hms/service/BusPassServiceTest.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.BusPassApplicationRequest;
import com.hms.dto.request.BusPassReviewRequest;
```

**Old DTO Usages:**
- Line 102: `BusPassApplicationRequest req = makeRequest()`
- Line 120: `BusPassApplicationRequest req = makeRequest()`
- Line 137: `BusPassReviewRequest req = new BusPassReviewRequest()`
- Line 159: `BusPassReviewRequest req = new BusPassReviewRequest()`
- Line 178: `BusPassReviewRequest req = new BusPassReviewRequest()`
- Line 214-215: `private BusPassApplicationRequest makeRequest()` + `BusPassApplicationRequest req = new BusPassApplicationRequest()`

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `BusPassApplicationRequest` | `BusPassApplicationRequestDTO` |
| `BusPassReviewRequest` | `BusPassReviewRequestDTO` |

---

### ComplaintLifecycleTest.java
**Location:** `src/test/java/com/hms/service/ComplaintLifecycleTest.java`

**Old DTO Imports Found:**
```java
import com.hms.dto.request.AssignTaskRequest;
import com.hms.dto.request.UpdateTaskStatusRequest;
import com.hms.dto.request.ValidateComplaintRequest;
```

**Old DTO Usages:**
- Line 139: `ValidateComplaintRequest req = new ValidateComplaintRequest()`
- Line 153: `AssignTaskRequest req = new AssignTaskRequest()`
- Line 169: `ValidateComplaintRequest req = new ValidateComplaintRequest()`
- Line 187: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()`
- Line 202: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()`
- Line 214: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()`
- Line 229: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()`
- Line 247: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()`
- Line 267: `UpdateTaskStatusRequest req = new UpdateTaskStatusRequest()`

**Change Mapping:**
| Old DTO | New DTO |
|---------|---------|
| `AssignTaskRequest` | `AssignTaskRequestDTO` |
| `UpdateTaskStatusRequest` | `UpdateTaskStatusRequestDTO` |
| `ValidateComplaintRequest` | `ValidateComplaintRequestDTO` |

---

## SUMMARY OF FILES REQUIRING CHANGES

### Files to Update (By Priority):

#### Priority 1: Service Interfaces & Implementations (Core Business Logic)
1. **BusPassService.java** - 3 DTOs
2. **ComplaintService.java** - 3 DTOs
3. **FeeService.java** - 2 DTOs
4. **RoomService.java** - 4 DTOs
5. **NotificationService.java** - 1 DTO
6. **MaintenanceTaskService.java** - 2 DTOs
7. **ApplicationServiceImpl.java** - 3 DTOs
8. **BusPassServiceImpl.java** - 3 DTOs
9. **ComplaintServiceImpl.java** - 3 DTOs
10. **FeeServiceImpl.java** - 2 DTOs
11. **RoomServiceImpl.java** - 4 DTOs
12. **NotificationServiceImpl.java** - 1 DTO
13. **MaintenanceTaskServiceImpl.java** - 2 DTOs

#### Priority 2: Controllers (API Layer)
1. **StudentController.java** - 8 DTOs
2. **AdminController.java** - 10 DTOs
3. **WardenController.java** - 8 DTOs
4. **MaintenanceController.java** - 3 DTOs

#### Priority 3: Tests
1. **AllocationServiceTest.java** - 3 DTOs
2. **BusPassServiceTest.java** - 2 DTOs
3. **ComplaintLifecycleTest.java** - 3 DTOs

---

## TOTAL STATISTICS

- **Total Files to Update:** 24 files
  - 4 Controllers
  - 7 Service Interfaces
  - 6 Service Implementations (ApplicationServiceImpl already uses NEW DTOs)
  - 3 Test Files

- **Total DTOs to Replace:**
  - Request DTOs: 10 replacements
  - Response DTOs: 8 replacements
  - **Total: 18 DTO replacements across 24 files**

- **Most Common DTOs to Replace:**
  - `ApplicationResponse` → `ApplicationResponseDTO` (Multiple files)
  - `RoomResponse` → `RoomResponseDTO` (Multiple files)
  - `ComplaintResponse` → `ComplaintResponseDTO` (Multiple files)
  - `BusPassResponse` → `BusPassResponseDTO` (Multiple files)
  - `FeePaymentResponse` → `FeePaymentResponseDTO` (Multiple files)

---

## CHANGE STRATEGY

### Option 1: Sequential File Updates
Update files in priority order (Services → Controllers → Tests)

### Option 2: Batch Replace with Multi-Replace Tool
Use bulk search and replace across all files simultaneously

### Recommended Approach:
1. Start with service interfaces (ensures consistency)
2. Update service implementations to match interfaces
3. Update controllers to match service interfaces
4. Update tests to match new signatures

