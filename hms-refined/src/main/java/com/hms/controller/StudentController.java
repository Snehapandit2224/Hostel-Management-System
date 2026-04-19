package com.hms.controller;

import com.hms.dto.request.*;
import com.hms.dto.response.*;
import com.hms.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * StudentController – GRASP Controller for all student-initiated use cases.
 *
 * Aggregates all student actions in one controller (High Cohesion):
 *   - Hostel Application
 *   - Fee Payment
 *   - Complaint Raising
 *   - Bus Pass
 *   - Notifications
 *
 * Security: all endpoints require ROLE_STUDENT (or ROLE_ADMIN for admin override).
 */
@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
public class StudentController {

    private final ApplicationService applicationService;
    private final RoomService roomService;
    private final FeeService feeService;
    private final ComplaintService complaintService;
    private final BusService busService;
    private final BusPassService busPassService;
    private final NotificationService notificationService;

    // ── Hostel Application ───────────────────────────────────

    /** POST /api/student/applications */
    @PostMapping("/applications")
    public ResponseEntity<ApiResponse<ApplicationResponseDTO>> applyForHostel(
            @Valid @RequestBody HostelApplicationRequestDTO req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        applicationService.submitApplication(auth.getName(), req),
                        "Hostel application submitted successfully"));
    }

    /** GET /api/student/applications */
    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<ApplicationResponseDTO>>> myApplications(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                applicationService.getMyApplications(auth.getName())));
    }

    /** GET /api/student/applications/{id} */
    @GetMapping("/applications/{id}")
    public ResponseEntity<ApiResponse<ApplicationResponseDTO>> getApplication(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                applicationService.getApplicationById(id, auth.getName())));
    }

    /** GET /api/student/rooms/available */
    @GetMapping({"/rooms/available", "/rooms/available/"})
    public ResponseEntity<ApiResponse<List<RoomResponseDTO>>> availableRooms() {
        List<RoomResponseDTO> rooms = roomService.getRoomsWithAvailableBeds().stream()
            .map(room -> RoomResponseDTO.builder()
                .id(room.getId())
                .roomNumber(room.getRoomNumber())
                .block(room.getBlock())
                .floor(room.getFloor())
                .capacity(room.getCapacity())
                .occupiedBeds(room.getOccupiedBeds())
                .availableBeds(room.getAvailableBeds())
                .allocationFee(room.getAllocationFee())
                .roomType(room.getRoomType())
                .status(room.getStatus())
                .beds(List.of())
                .build())
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(rooms));
    }

    /** GET /api/student/bus/routes */
    @GetMapping({"/bus/routes", "/bus/routes/"})
    public ResponseEntity<ApiResponse<List<BusRouteResponseDTO>>> availableBusRoutes() {
        return ResponseEntity.ok(ApiResponse.success(busService.getAvailableRoutes()));
    }

    /** GET /api/student/bus/routes/{routeId}/buses */
    @GetMapping({"/bus/routes/{routeId}/buses", "/bus/routes/{routeId}/buses/"})
    public ResponseEntity<ApiResponse<List<BusResponseDTO>>> availableBusesForRoute(@PathVariable Long routeId) {
        return ResponseEntity.ok(ApiResponse.success(busService.getAvailableBusesByRoute(routeId)));
    }

    // ── Fee Payment ──────────────────────────────────────────

    /**
     * POST /api/student/payments/initiate
     *
     * Factory Method Pattern is invoked inside FeeService.
     * paymentMethod: CARD | UPI | NET_BANKING | RAZORPAY
     */
    @PostMapping("/payments/initiate")
    public ResponseEntity<ApiResponse<FeePaymentResponseDTO>> initiatePayment(
            @Valid @RequestBody InitiatePaymentRequestDTO req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        feeService.initiatePayment(auth.getName(), req),
                        "Payment processed"));
    }

    /** GET /api/student/payments */
    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<List<FeePaymentResponseDTO>>> myPayments(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(feeService.getMyPayments(auth.getName())));
    }

    /** GET /api/student/payments/{id} */
    @GetMapping("/payments/{id}")
    public ResponseEntity<ApiResponse<FeePaymentResponseDTO>> getPayment(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(feeService.getPaymentById(id, auth.getName())));
    }

    // ── Complaint ────────────────────────────────────────────

    /** POST /api/student/complaints */
    @PostMapping("/complaints")
    public ResponseEntity<ApiResponse<ComplaintResponseDTO>> raiseComplaint(
            @Valid @RequestBody ComplaintRequestDTO req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        complaintService.raiseComplaint(auth.getName(), req),
                        "Complaint submitted successfully"));
    }

    /** GET /api/student/complaints */
    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponseDTO>>> myComplaints(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                complaintService.getMyComplaints(auth.getName())));
    }

    /** GET /api/student/complaints/{id} */
    @GetMapping("/complaints/{id}")
    public ResponseEntity<ApiResponse<ComplaintResponseDTO>> getComplaint(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(complaintService.getComplaintById(id, auth.getName())));
    }

    // ── Bus Pass ─────────────────────────────────────────────

    /** POST /api/student/bus-pass/apply */
    @PostMapping("/bus-pass/apply")
    public ResponseEntity<ApiResponse<BusPassResponseDTO>> applyBusPass(
            @Valid @RequestBody BusPassApplicationRequestDTO req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        busPassService.applyForBusPass(auth.getName(), req),
                        "Bus pass application submitted"));
    }

    /** GET /api/student/bus-pass */
    @GetMapping("/bus-pass")
    public ResponseEntity<ApiResponse<List<BusPassResponseDTO>>> myBusPasses(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                busPassService.getMyBusPasses(auth.getName())));
    }

    /** GET /api/student/bus-pass/{id} */
    @GetMapping("/bus-pass/{id}")
    public ResponseEntity<ApiResponse<BusPassResponseDTO>> getBusPass(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                busPassService.getById(id, auth.getName())));
    }

    /** DELETE /api/student/bus-pass/{id}/cancel */
    @DeleteMapping("/bus-pass/{id}/cancel")
    public ResponseEntity<ApiResponse<BusPassResponseDTO>> cancelBusPass(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                busPassService.cancelBusPass(id, auth.getName()),
                "Bus pass cancelled"));
    }

    // ── Notifications ────────────────────────────────────────

    /** GET /api/student/notifications */
    @GetMapping("/notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponseDTO>>> myNotifications(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationService.getMyNotifications(auth.getName())));
    }

    /** GET /api/student/notifications/unread-count */
    @GetMapping("/notifications/unread-count")
    public ResponseEntity<ApiResponse<Long>> unreadCount(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationService.getUnreadCount(auth.getName())));
    }

    /** PUT /api/student/notifications/{id}/read */
    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @PathVariable Long id, Authentication auth) {
        notificationService.markAsRead(id, auth.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Marked as read"));
    }

    /** PUT /api/student/notifications/read-all */
    @PutMapping("/notifications/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllRead(Authentication auth) {
        notificationService.markAllAsRead(auth.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "All notifications marked as read"));
    }
}
