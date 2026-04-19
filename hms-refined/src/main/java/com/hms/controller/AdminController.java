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
import java.util.Map;

/**
 * AdminController – GRASP Controller for Admin use cases.
 *
 * Admin has full access to all modules plus:
 *   - Bus Pass approval
 *   - Room & Bed creation
 *   - All reports
 *   - User management
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AuthService authService;
    private final RoomService roomService;
    private final BusService busService;
    private final BusPassService busPassService;
    private final ApplicationService applicationService;
    private final FeeService feeService;
    private final ComplaintService complaintService;
    private final MaintenanceTaskService taskService;
    private final ReportService reportService;

    // ── User Management ─────────────────────────────────────

    /**
     * POST /api/admin/users
     * Admin creates users of any role (student/staff/warden/admin).
     */
    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponseDTO>> createUser(
            @Valid @RequestBody RegisterRequestDTO req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(authService.createUserByAdmin(req), "User created"));
    }

    // ── Room & Bed Setup ─────────────────────────────────────

    /**
     * POST /api/admin/rooms
     * Admin creates hostel rooms.
     */
    @PostMapping("/rooms")
    public ResponseEntity<ApiResponse<RoomResponseDTO>> createRoom(
            @Valid @RequestBody CreateRoomRequestDTO req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(roomService.createRoom(req), "Room created"));
    }

    /**
     * POST /api/admin/rooms/{roomId}/beds
     * Admin adds beds to a room.
     */
    @PostMapping("/rooms/{roomId}/beds")
    public ResponseEntity<ApiResponse<BedResponseDTO>> addBed(
            @PathVariable Long roomId,
            @Valid @RequestBody CreateBedRequestDTO req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(roomService.addBed(roomId, req), "Bed added"));
    }

    /** GET /api/admin/rooms */
    @GetMapping("/rooms")
    public ResponseEntity<ApiResponse<List<RoomResponseDTO>>> allRooms() {
        return ResponseEntity.ok(ApiResponse.success(roomService.getAllRooms()));
    }

    /** GET /api/admin/rooms/{id} */
    @GetMapping("/rooms/{id}")
    public ResponseEntity<ApiResponse<RoomResponseDTO>> getRoom(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(roomService.getRoomById(id)));
    }

    /** PUT /api/admin/rooms/{id}/status */
    @PutMapping("/rooms/{id}/status")
    public ResponseEntity<ApiResponse<Void>> updateRoomStatus(
            @PathVariable Long id, @RequestParam String status) {
        roomService.updateRoomStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(null, "Room status updated"));
    }

    // ── Bus Network ─────────────────────────────────────────

    /** POST /api/admin/bus/routes */
    @PostMapping("/bus/routes")
    public ResponseEntity<ApiResponse<BusRouteResponseDTO>> createBusRoute(
            @Valid @RequestBody CreateBusRouteRequestDTO req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(busService.createRoute(req), "Bus route created"));
    }

    /** GET /api/admin/bus/routes */
    @GetMapping("/bus/routes")
    public ResponseEntity<ApiResponse<List<BusRouteResponseDTO>>> allBusRoutes() {
        return ResponseEntity.ok(ApiResponse.success(busService.getAllRoutes()));
    }

    /** GET /api/admin/bus/routes/{routeId}/buses */
    @GetMapping("/bus/routes/{routeId}/buses")
    public ResponseEntity<ApiResponse<List<BusResponseDTO>>> busesByRoute(@PathVariable Long routeId) {
        return ResponseEntity.ok(ApiResponse.success(busService.getAvailableBusesByRoute(routeId)));
    }

    /** POST /api/admin/bus/routes/{routeId}/buses */
    @PostMapping("/bus/routes/{routeId}/buses")
    public ResponseEntity<ApiResponse<BusResponseDTO>> createBus(
            @PathVariable Long routeId,
            @Valid @RequestBody CreateBusRequestDTO req) {
        req.setRouteId(routeId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(busService.createBus(req), "Bus created"));
    }

    // ── Bus Pass ─────────────────────────────────────────────

    /** GET /api/admin/bus-pass */
    @GetMapping("/bus-pass")
    public ResponseEntity<ApiResponse<List<BusPassResponseDTO>>> allBusPasses() {
        return ResponseEntity.ok(ApiResponse.success(busPassService.getAllPasses()));
    }

    /** GET /api/admin/bus-pass/pending */
    @GetMapping("/bus-pass/pending")
    public ResponseEntity<ApiResponse<List<BusPassResponseDTO>>> pendingPasses() {
        return ResponseEntity.ok(ApiResponse.success(busPassService.getPassesByStatus("PENDING")));
    }

    /**
     * PUT /api/admin/bus-pass/{id}/review
     * Admin approves or rejects a bus pass application.
     */
    @PutMapping("/bus-pass/{id}/review")
    public ResponseEntity<ApiResponse<BusPassResponseDTO>> reviewBusPass(
            @PathVariable Long id,
            @Valid @RequestBody BusPassReviewRequestDTO req,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                busPassService.reviewBusPass(id, auth.getName(), req),
                "Bus pass application reviewed"));
    }

    // ── All Applications ─────────────────────────────────────

    /** GET /api/admin/applications */
    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<ApplicationResponseDTO>>> allApplications() {
        return ResponseEntity.ok(ApiResponse.success(applicationService.getAllApplications()));
    }

    // ── All Payments ─────────────────────────────────────────

    /** GET /api/admin/payments */
    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<List<FeePaymentResponseDTO>>> allPayments() {
        return ResponseEntity.ok(ApiResponse.success(feeService.getAllPayments()));
    }

    // ── All Complaints & Tasks ───────────────────────────────

    /** GET /api/admin/complaints */
    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponseDTO>>> allComplaints() {
        return ResponseEntity.ok(ApiResponse.success(complaintService.getAllComplaints()));
    }

    /** GET /api/admin/tasks */
    @GetMapping("/tasks")
    public ResponseEntity<ApiResponse<List<MaintenanceTaskResponseDTO>>> allTasks() {
        return ResponseEntity.ok(ApiResponse.success(taskService.getAllTasks()));
    }

    // ── Reports ──────────────────────────────────────────────

    /** GET /api/admin/reports/occupancy */
    @GetMapping("/reports/occupancy")
    public ResponseEntity<ApiResponse<Map<String, Object>>> occupancyReport(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.generateOccupancyReport(auth.getName())));
    }

    /** GET /api/admin/reports/fees?period=2025-Q1 */
    @GetMapping("/reports/fees")
    public ResponseEntity<ApiResponse<Map<String, Object>>> feeReport(
            @RequestParam(defaultValue = "ALL") String period, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.generateFeeReport(auth.getName(), period)));
    }

    /** GET /api/admin/reports/complaints */
    @GetMapping("/reports/complaints")
    public ResponseEntity<ApiResponse<Map<String, Object>>> complaintReport(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.generateComplaintReport(auth.getName())));
    }

    /** GET /api/admin/reports/maintenance */
    @GetMapping("/reports/maintenance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> maintenanceReport(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.generateMaintenanceReport(auth.getName())));
    }
}
