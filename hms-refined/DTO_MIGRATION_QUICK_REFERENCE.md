# DTO Migration - Quick Reference & Batch Mapping

## Complete DTO Mapping Table

| # | Category | Old DTO Name | New DTO Name | Files Affected |
|---|----------|--------------|--------------|-----------------|
| 1 | Request | ApplicationReviewRequest | ApplicationReviewRequestDTO | WardenController, ApplicationService, ApplicationServiceImpl, AllocationServiceTest |
| 2 | Request | AssignTaskRequest | AssignTaskRequestDTO | WardenController, ComplaintService, ComplaintServiceImpl, ComplaintLifecycleTest |
| 3 | Request | BusPassApplicationRequest | BusPassApplicationRequestDTO | StudentController, BusPassService, BusPassServiceImpl, BusPassServiceTest |
| 4 | Request | BusPassReviewRequest | BusPassReviewRequestDTO | AdminController, BusPassService, BusPassServiceImpl, BusPassServiceTest |
| 5 | Request | CreateBedRequest | CreateBedRequestDTO | AdminController, RoomService, RoomServiceImpl |
| 6 | Request | CreateRoomRequest | CreateRoomRequestDTO | AdminController, RoomService, RoomServiceImpl |
| 7 | Request | HostelApplicationRequest | HostelApplicationRequestDTO | StudentController, ApplicationService, ApplicationServiceImpl, AllocationServiceTest |
| 8 | Request | InitiatePaymentRequest | InitiatePaymentRequestDTO | StudentController, FeeService, FeeServiceImpl |
| 9 | Request | UpdateTaskStatusRequest | UpdateTaskStatusRequestDTO | MaintenanceController, MaintenanceTaskService, MaintenanceTaskServiceImpl, ComplaintLifecycleTest |
| 10 | Request | ValidateComplaintRequest | ValidateComplaintRequestDTO | WardenController, ComplaintService, ComplaintServiceImpl, ComplaintLifecycleTest |
| 11 | Response | ApplicationResponse | ApplicationResponseDTO | StudentController, WardenController, AdminController, ApplicationService, ApplicationServiceImpl, AllocationServiceTest |
| 12 | Response | BedResponse | BedResponseDTO | AdminController, RoomService, RoomServiceImpl |
| 13 | Response | BusPassResponse | BusPassResponseDTO | StudentController, AdminController, BusPassService, BusPassServiceImpl |
| 14 | Response | ComplaintResponse | ComplaintResponseDTO | StudentController, WardenController, AdminController, ComplaintService, ComplaintServiceImpl |
| 15 | Response | FeePaymentResponse | FeePaymentResponseDTO | StudentController, WardenController, AdminController, FeeService, FeeServiceImpl |
| 16 | Response | MaintenanceTaskResponse | MaintenanceTaskResponseDTO | AdminController, MaintenanceController, MaintenanceTaskService, MaintenanceTaskServiceImpl |
| 17 | Response | NotificationResponse | NotificationResponseDTO | StudentController, WardenController, MaintenanceController, NotificationService, NotificationServiceImpl |
| 18 | Response | RoomResponse | RoomResponseDTO | AdminController, WardenController, RoomService, RoomServiceImpl |

---

## Import Statement Replacements

### Request DTOs - Import Changes

```java
// OLD IMPORTS (Remove these)
import com.hms.dto.request.ApplicationReviewRequest;
import com.hms.dto.request.AssignTaskRequest;
import com.hms.dto.request.BusPassApplicationRequest;
import com.hms.dto.request.BusPassReviewRequest;
import com.hms.dto.request.CreateBedRequest;
import com.hms.dto.request.CreateRoomRequest;
import com.hms.dto.request.HostelApplicationRequest;
import com.hms.dto.request.InitiatePaymentRequest;
import com.hms.dto.request.UpdateTaskStatusRequest;
import com.hms.dto.request.ValidateComplaintRequest;

// NEW IMPORTS (Add these)
import com.hms.dto.request.ApplicationReviewRequestDTO;
import com.hms.dto.request.AssignTaskRequestDTO;
import com.hms.dto.request.BusPassApplicationRequestDTO;
import com.hms.dto.request.BusPassReviewRequestDTO;
import com.hms.dto.request.CreateBedRequestDTO;
import com.hms.dto.request.CreateRoomRequestDTO;
import com.hms.dto.request.HostelApplicationRequestDTO;
import com.hms.dto.request.InitiatePaymentRequestDTO;
import com.hms.dto.request.UpdateTaskStatusRequestDTO;
import com.hms.dto.request.ValidateComplaintRequestDTO;
```

### Response DTOs - Import Changes

```java
// OLD IMPORTS (Remove these)
import com.hms.dto.response.ApplicationResponse;
import com.hms.dto.response.BedResponse;
import com.hms.dto.response.BusPassResponse;
import com.hms.dto.response.ComplaintResponse;
import com.hms.dto.response.FeePaymentResponse;
import com.hms.dto.response.MaintenanceTaskResponse;
import com.hms.dto.response.NotificationResponse;
import com.hms.dto.response.RoomResponse;

// NEW IMPORTS (Add these)
import com.hms.dto.response.ApplicationResponseDTO;
import com.hms.dto.response.BedResponseDTO;
import com.hms.dto.response.BusPassResponseDTO;
import com.hms.dto.response.ComplaintResponseDTO;
import com.hms.dto.response.FeePaymentResponseDTO;
import com.hms.dto.response.MaintenanceTaskResponseDTO;
import com.hms.dto.response.NotificationResponseDTO;
import com.hms.dto.response.RoomResponseDTO;
```

---

## Files by Category

### CONTROLLERS (4 files)

#### AdminController.java
- Remove: `import com.hms.dto.request.CreateBedRequest;`
- Remove: `import com.hms.dto.request.CreateRoomRequest;`
- Remove: `import com.hms.dto.request.BusPassReviewRequest;`
- Remove: `import com.hms.dto.response.BedResponse;`
- Remove: `import com.hms.dto.response.BusPassResponse;`
- Remove: `import com.hms.dto.response.RoomResponse;`
- Remove: `import com.hms.dto.response.ApplicationResponse;`
- Remove: `import com.hms.dto.response.FeePaymentResponse;`
- Remove: `import com.hms.dto.response.ComplaintResponse;`
- Remove: `import com.hms.dto.response.MaintenanceTaskResponse;`
- Add all corresponding new DTO imports (shown above)
- Replace all DTO usages in method signatures

#### StudentController.java
- Remove: `import com.hms.dto.request.HostelApplicationRequest;`
- Remove: `import com.hms.dto.request.InitiatePaymentRequest;`
- Remove: `import com.hms.dto.request.BusPassApplicationRequest;`
- Remove: `import com.hms.dto.response.ApplicationResponse;`
- Remove: `import com.hms.dto.response.FeePaymentResponse;`
- Remove: `import com.hms.dto.response.ComplaintResponse;`
- Remove: `import com.hms.dto.response.BusPassResponse;`
- Remove: `import com.hms.dto.response.NotificationResponse;`
- Add all corresponding new DTO imports (shown above)
- Replace all DTO usages in method signatures

#### WardenController.java
- Remove: `import com.hms.dto.request.ApplicationReviewRequest;`
- Remove: `import com.hms.dto.request.ValidateComplaintRequest;`
- Remove: `import com.hms.dto.request.AssignTaskRequest;`
- Remove: `import com.hms.dto.response.ApplicationResponse;`
- Remove: `import com.hms.dto.response.ComplaintResponse;`
- Remove: `import com.hms.dto.response.FeePaymentResponse;`
- Remove: `import com.hms.dto.response.RoomResponse;`
- Remove: `import com.hms.dto.response.NotificationResponse;`
- Add all corresponding new DTO imports (shown above)
- Replace all DTO usages in method signatures

#### MaintenanceController.java
- Remove: `import com.hms.dto.request.UpdateTaskStatusRequest;`
- Remove: `import com.hms.dto.response.MaintenanceTaskResponse;`
- Remove: `import com.hms.dto.response.NotificationResponse;`
- Add all corresponding new DTO imports (shown above)
- Replace all DTO usages in method signatures

---

### SERVICE INTERFACES (7 files)

#### ApplicationService.java
**Status:** ✅ Already uses new DTOs - NO CHANGES NEEDED

#### BusPassService.java
- Replace: `BusPassApplicationRequest` → `BusPassApplicationRequestDTO`
- Replace: `BusPassReviewRequest` → `BusPassReviewRequestDTO`
- Replace: `BusPassResponse` → `BusPassResponseDTO`

#### ComplaintService.java
- Replace: `AssignTaskRequest` → `AssignTaskRequestDTO`
- Replace: `ValidateComplaintRequest` → `ValidateComplaintRequestDTO`
- Replace: `ComplaintResponse` → `ComplaintResponseDTO`

#### FeeService.java
- Replace: `InitiatePaymentRequest` → `InitiatePaymentRequestDTO`
- Replace: `FeePaymentResponse` → `FeePaymentResponseDTO`

#### RoomService.java
- Replace: `CreateBedRequest` → `CreateBedRequestDTO`
- Replace: `CreateRoomRequest` → `CreateRoomRequestDTO`
- Replace: `BedResponse` → `BedResponseDTO`
- Replace: `RoomResponse` → `RoomResponseDTO`

#### NotificationService.java
- Replace: `NotificationResponse` → `NotificationResponseDTO`

#### MaintenanceTaskService.java
- Replace: `UpdateTaskStatusRequest` → `UpdateTaskStatusRequestDTO`
- Replace: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`

---

### SERVICE IMPLEMENTATIONS (7 files)

#### ApplicationServiceImpl.java
- Replace: `ApplicationReviewRequest` → `ApplicationReviewRequestDTO`
- Replace: `HostelApplicationRequest` → `HostelApplicationRequestDTO`
- Replace: `ApplicationResponse` → `ApplicationResponseDTO`
- Update method signatures AND builder calls (`.builder()`)

#### BusPassServiceImpl.java
- Replace: `BusPassApplicationRequest` → `BusPassApplicationRequestDTO`
- Replace: `BusPassReviewRequest` → `BusPassReviewRequestDTO`
- Replace: `BusPassResponse` → `BusPassResponseDTO`
- Update method signatures AND builder calls (`.builder()`)

#### ComplaintServiceImpl.java
- Replace: `AssignTaskRequest` → `AssignTaskRequestDTO`
- Replace: `ValidateComplaintRequest` → `ValidateComplaintRequestDTO`
- Replace: `ComplaintResponse` → `ComplaintResponseDTO`
- Update method signatures AND builder calls (`.builder()`)

#### FeeServiceImpl.java
- Replace: `InitiatePaymentRequest` → `InitiatePaymentRequestDTO`
- Replace: `FeePaymentResponse` → `FeePaymentResponseDTO`
- Update method signatures AND builder calls (`.builder()`)

#### RoomServiceImpl.java
- Replace: `CreateBedRequest` → `CreateBedRequestDTO`
- Replace: `CreateRoomRequest` → `CreateRoomRequestDTO`
- Replace: `BedResponse` → `BedResponseDTO`
- Replace: `RoomResponse` → `RoomResponseDTO`
- Update method signatures AND helper method names AND builder calls

#### NotificationServiceImpl.java
- Replace: `NotificationResponse` → `NotificationResponseDTO`
- Update method signatures AND builder calls (`.builder()`)

#### MaintenanceTaskServiceImpl.java
- Replace: `UpdateTaskStatusRequest` → `UpdateTaskStatusRequestDTO`
- Replace: `MaintenanceTaskResponse` → `MaintenanceTaskResponseDTO`
- Update method signatures AND builder calls (`.builder()`)

---

### TEST FILES (3 files)

#### AllocationServiceTest.java
- Replace: `ApplicationReviewRequest` → `ApplicationReviewRequestDTO`
- Replace: `HostelApplicationRequest` → `HostelApplicationRequestDTO`
- Replace: `ApplicationResponse` → `ApplicationResponseDTO`
- Update variable declarations AND constructor calls

#### BusPassServiceTest.java
- Replace: `BusPassApplicationRequest` → `BusPassApplicationRequestDTO`
- Replace: `BusPassReviewRequest` → `BusPassReviewRequestDTO`
- Update variable declarations AND constructor calls AND method return types

#### ComplaintLifecycleTest.java
- Replace: `AssignTaskRequest` → `AssignTaskRequestDTO`
- Replace: `UpdateTaskStatusRequest` → `UpdateTaskStatusRequestDTO`
- Replace: `ValidateComplaintRequest` → `ValidateComplaintRequestDTO`
- Update variable declarations AND constructor calls

---

## Execution Checklist

### Phase 1: Service Interfaces (Update in order)
- [ ] BusPassService.java
- [ ] ComplaintService.java
- [ ] FeeService.java
- [ ] RoomService.java
- [ ] NotificationService.java
- [ ] MaintenanceTaskService.java
- [ ] ApplicationService.java (Check - already done)

### Phase 2: Service Implementations (Must match Phase 1)
- [ ] BusPassServiceImpl.java
- [ ] ComplaintServiceImpl.java
- [ ] FeeServiceImpl.java
- [ ] RoomServiceImpl.java
- [ ] NotificationServiceImpl.java
- [ ] MaintenanceTaskServiceImpl.java
- [ ] ApplicationServiceImpl.java

### Phase 3: Controllers (Must match Phase 2)
- [ ] StudentController.java
- [ ] AdminController.java
- [ ] WardenController.java
- [ ] MaintenanceController.java

### Phase 4: Tests (Update to match Phase 2-3)
- [ ] AllocationServiceTest.java
- [ ] BusPassServiceTest.java
- [ ] ComplaintLifecycleTest.java

### Phase 5: Verification
- [ ] Compile project successfully
- [ ] Run all tests
- [ ] Check for any remaining errors

---

## Common Replacement Patterns

### Pattern 1: Import Statements
```
Search: import com.hms.dto.request.ApplicationReviewRequest;
Replace: import com.hms.dto.request.ApplicationReviewRequestDTO;
```

### Pattern 2: Method Parameter Types
```
Search: ApplicationReviewRequest req
Replace: ApplicationReviewRequestDTO req
```

### Pattern 3: Method Return Types
```
Search: public ApplicationResponse submitApplication(
Replace: public ApplicationResponseDTO submitApplication(
```

### Pattern 4: Variable Declarations
```
Search: ApplicationResponse response = 
Replace: ApplicationResponseDTO response = 
```

### Pattern 5: Constructor Calls
```
Search: new ApplicationReviewRequest()
Replace: new ApplicationReviewRequestDTO()
```

### Pattern 6: Builder Calls
```
Search: ApplicationResponse.builder()
Replace: ApplicationResponseDTO.builder()
```

### Pattern 7: List Types
```
Search: List<ApplicationResponse>
Replace: List<ApplicationResponseDTO>
```

---

## Notes for Bulk Replacement

When using find-and-replace tools:
1. **Case Sensitivity**: Ensure case-sensitive matching is ON
2. **Whole Words**: Enable whole-word matching to avoid partial replacements
3. **Scope**: Apply replacements only to src/main/java and src/test/java directories
4. **Backup**: Consider committing current state to git before bulk replacements
5. **Verification**: After bulk replacements, run compiler to check for any issues

