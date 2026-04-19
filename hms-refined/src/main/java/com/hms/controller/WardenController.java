package com.hms.controller;

import com.hms.dto.request.*;
import com.hms.dto.response.*;
import com.hms.entity.Room;
import com.hms.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * WardenController – GRASP Controller for Warden use cases.
 *
 * UML Fix: Warden is now a fully authenticated role with scoped access.
 * UML Fix: Warden delegates all business logic to service layer
 *           (Low Coupling + High Cohesion fix from UML review).
 *
 * Warden responsibilities:
 *   - Review hostel applications
 *   - Allocate rooms + beds
 *   - Validate complaints and assign to staff
 *   - Verify fee payments
 *   - View reports
 */
@RestController
@RequestMapping("/api/warden")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('WARDEN','ADMIN')")
public class WardenController {

    private final ApplicationService applicationService;
    private final ComplaintService complaintService;
    private final FeeService feeService;
    private final RoomService roomService;
    private final NotificationService notificationService;
    private final ReportService reportService;
    private final MaintenanceStaffService maintenanceStaffService;

    // ── Applications ─────────────────────────────────────────

    /** GET /api/warden/applications */
    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<ApplicationResponseDTO>>> allApplications() {
        return ResponseEntity.ok(ApiResponse.success(applicationService.getAllApplications()));
    }

    /** GET /api/warden/applications?status=SUBMITTED */
    @GetMapping("/applications/by-status")
    public ResponseEntity<ApiResponse<List<ApplicationResponseDTO>>> byStatus(
            @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.success(
                applicationService.getApplicationsByStatus(status)));
    }

    /**
     * PUT /api/warden/applications/{id}/review
     * Approve / Reject / Waitlist + optional immediate room+bed allocation.
     */
    @PutMapping("/applications/{id}/review")
    public ResponseEntity<ApiResponse<ApplicationResponseDTO>> reviewApplication(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationReviewRequestDTO req,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                applicationService.reviewApplication(id, auth.getName(), req),
                "Application reviewed"));
    }

    /**
     * POST /api/warden/applications/{id}/allocate
     * Explicitly allocate a specific room + bed to an approved application.
     */
    @PostMapping("/applications/{id}/allocate")
    public ResponseEntity<ApiResponse<ApplicationResponseDTO>> allocate(
            @PathVariable Long id,
            @RequestParam(required = false) Long roomId,
            @RequestParam Long bedId,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                applicationService.allocateRoomAndBed(id, roomId, bedId, auth.getName()),
                "Room and bed allocated successfully"));
    }

    // ── Complaints ───────────────────────────────────────────

    /** GET /api/warden/staff – List all maintenance staff for dropdown */
    @GetMapping("/staff")
    public ResponseEntity<ApiResponse<List<MaintenanceStaffResponseDTO>>> allStaff() {
        return ResponseEntity.ok(ApiResponse.success(maintenanceStaffService.getAllStaff()));
    }

    /** GET /api/warden/complaints */
    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponseDTO>>> allComplaints() {
        return ResponseEntity.ok(ApiResponse.success(complaintService.getAllComplaints()));
    }

    /** GET /api/warden/complaints/by-status?status=NEW */
    @GetMapping("/complaints/by-status")
    public ResponseEntity<ApiResponse<List<ComplaintResponseDTO>>> complaintsByStatus(
            @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.success(
                complaintService.getComplaintsByStatus(status)));
    }

    /** PUT /api/warden/complaints/{id}/validate */
    @PutMapping("/complaints/{id}/validate")
    public ResponseEntity<ApiResponse<ComplaintResponseDTO>> validateComplaint(
            @PathVariable Long id,
            @Valid @RequestBody ValidateComplaintRequestDTO req,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                complaintService.validateComplaint(id, auth.getName(), req),
                "Complaint reviewed"));
    }

    /** POST /api/warden/complaints/{id}/assign */
    @PostMapping("/complaints/{id}/assign")
    public ResponseEntity<ApiResponse<ComplaintResponseDTO>> assignToStaff(
            @PathVariable Long id,
            @Valid @RequestBody AssignTaskRequestDTO req,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                complaintService.assignToStaff(id, auth.getName(), req),
                "Complaint assigned to maintenance staff"));
    }

    // ── Fee Verification ─────────────────────────────────────

    /** GET /api/warden/payments */
    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<List<FeePaymentResponseDTO>>> allPayments() {
        return ResponseEntity.ok(ApiResponse.success(feeService.getAllPayments()));
    }

    /** PUT /api/warden/payments/{id}/verify */
    @PutMapping("/payments/{id}/verify")
    public ResponseEntity<ApiResponse<FeePaymentResponseDTO>> verifyPayment(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                feeService.verifyPayment(id, auth.getName()),
                "Payment verified"));
    }

    // ── Room Management ──────────────────────────────────────

    /** GET /api/warden/rooms */
    @GetMapping("/rooms")
    public ResponseEntity<ApiResponse<List<RoomResponseDTO>>> allRooms() {
        return ResponseEntity.ok(ApiResponse.success(roomService.getAllRooms()));
    }

    /** GET /api/warden/rooms/available */
    @GetMapping("/rooms/available")
    public ResponseEntity<ApiResponse<List<RoomResponseDTO>>> availableRooms() {
        return ResponseEntity.ok(ApiResponse.success(roomService.getRoomsWithAvailableBeds()));
    }

    /** PUT /api/warden/rooms/{id}/status */
    @PutMapping("/rooms/{id}/status")
    public ResponseEntity<ApiResponse<RoomResponseDTO>> updateRoomStatus(
            @PathVariable Long id, @RequestParam String status) {
        Room room = roomService.updateRoomStatusAndReturn(id, status);
        return ResponseEntity.ok(ApiResponse.success(toRoomResponse(room), "Room status updated"));
    }

    /** GET /api/warden/rooms/{id}/occupants – Get list of occupants in a full room */
    @GetMapping("/rooms/{id}/occupants")
    public ResponseEntity<ApiResponse<List<OccupantResponseDTO>>> getOccupants(
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(roomService.getOccupants(id)));
    }

    /** POST /api/warden/rooms/{id}/evict-occupant – Evict a student from a bed */
    @PostMapping("/rooms/{id}/evict-occupant")
    public ResponseEntity<ApiResponse<RoomResponseDTO>> evictOccupant(
            @PathVariable Long id,
            @Valid @RequestBody EvictOccupantRequestDTO request) {
        return ResponseEntity.ok(ApiResponse.success(
                roomService.evictOccupant(id, request),
                "Occupant evicted successfully"));
    }
    
    private RoomResponseDTO toRoomResponse(Room room) {
        return RoomResponseDTO.builder()
                .id(room.getId())
                .block(room.getBlock())
                .roomNumber(room.getRoomNumber())
                .floor(room.getFloor())
                .capacity(room.getCapacity())
                .roomType(room.getRoomType().name())
                .status(room.getStatus().name())
                .beds(room.getBeds() != null ? room.getBeds().stream()
                    .map(b -> BedResponseDTO.builder()
                        .id(b.getId())
                        .bedLabel(b.getBedLabel())
                        .status(b.getStatus().name())
                        .build())
                    .toList() : List.of())
                .build();
    }

    // ── Notifications ────────────────────────────────────────

    /** GET /api/warden/notifications */
    @GetMapping("/notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponseDTO>>> myNotifications(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationService.getMyNotifications(auth.getName())));
    }

    // ── Reports ──────────────────────────────────────────────

    /** GET /api/warden/reports/occupancy */
    @GetMapping("/reports/occupancy")
    public ResponseEntity<ApiResponse<Object>> occupancyReport(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.generateOccupancyReport(auth.getName())));
    }

    /** GET /api/warden/reports/complaints */
    @GetMapping("/reports/complaints")
    public ResponseEntity<ApiResponse<Object>> complaintReport(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.generateComplaintReport(auth.getName())));
    }
}
