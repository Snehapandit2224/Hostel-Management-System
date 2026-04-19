package com.hms.controller;

import com.hms.dto.request.UpdateTaskStatusRequestDTO;
import com.hms.dto.response.*;
import com.hms.service.MaintenanceTaskService;
import com.hms.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MaintenanceController – GRASP Controller for Maintenance Staff use cases.
 *
 * Staff can only view and update their own assigned tasks.
 * Warden/Admin can view all tasks.
 */
@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('MAINTENANCE_STAFF','WARDEN','ADMIN')")
public class MaintenanceController {

    private final MaintenanceTaskService taskService;
    private final NotificationService notificationService;

    /** GET /api/maintenance/tasks/my  – staff sees only own tasks */
    @GetMapping("/tasks/my")
    @PreAuthorize("hasAnyRole('MAINTENANCE_STAFF')")
    public ResponseEntity<ApiResponse<List<MaintenanceTaskResponseDTO>>> myTasks(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(taskService.getMyTasks(auth.getName())));
    }

    /** GET /api/maintenance/tasks  – warden/admin sees all */
    @GetMapping("/tasks")
    @PreAuthorize("hasAnyRole('WARDEN','ADMIN')")
    public ResponseEntity<ApiResponse<List<MaintenanceTaskResponseDTO>>> allTasks() {
        return ResponseEntity.ok(ApiResponse.success(taskService.getAllTasks()));
    }

    /** GET /api/maintenance/tasks/{id} */
    @GetMapping("/tasks/{id}")
    public ResponseEntity<ApiResponse<MaintenanceTaskResponseDTO>> getTask(
            @PathVariable Long id, Authentication auth) {
        // SECURITY FIX: Maintenance staff can only view their assigned tasks
        // Warden/Admin can view any task (no restriction at service level)
        if (auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MAINTENANCE_STAFF"))) {
            return ResponseEntity.ok(ApiResponse.success(
                    taskService.getTaskByIdForStaff(id, auth.getName())));
        } else {
            // Warden or Admin — can see any task
            return ResponseEntity.ok(ApiResponse.success(taskService.getTaskById(id)));
        }
    }

    /** GET /api/maintenance/tasks/by-status?status=IN_PROGRESS */
    @GetMapping("/tasks/by-status")
    public ResponseEntity<ApiResponse<List<MaintenanceTaskResponseDTO>>> byStatus(
            @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.success(taskService.getTasksByStatus(status)));
    }

    /**
     * PUT /api/maintenance/tasks/{id}/status
     *
     * Staff updates task through the state machine:
     *   ACKNOWLEDGED → IN_PROGRESS → QUALITY_CHECK → COMPLETED
     * Observer fires on every transition.
     */
    @PutMapping("/tasks/{id}/status")
    @PreAuthorize("hasAnyRole('MAINTENANCE_STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<MaintenanceTaskResponseDTO>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskStatusRequestDTO req,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                taskService.updateTaskStatus(id, auth.getName(), req),
                "Task status updated"));
    }

    /** GET /api/maintenance/notifications */
    @GetMapping("/notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponseDTO>>> myNotifications(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationService.getMyNotifications(auth.getName())));
    }

    /** PUT /api/maintenance/notifications/{id}/read */
    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markNotificationRead(
            @PathVariable Long id, Authentication auth) {
        notificationService.markAsRead(id, auth.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Notification marked as read"));
    }
}
