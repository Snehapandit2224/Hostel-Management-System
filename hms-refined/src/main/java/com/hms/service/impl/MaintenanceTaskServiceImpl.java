package com.hms.service.impl;

import com.hms.dto.request.UpdateTaskStatusRequestDTO;
import com.hms.dto.response.MaintenanceTaskResponseDTO;
import com.hms.entity.*;
import com.hms.exception.*;
import com.hms.observer.EventPayload;
import com.hms.observer.EventPublisher;
import com.hms.observer.HmsEvent;
import com.hms.repository.*;
import com.hms.service.MaintenanceTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MaintenanceTaskServiceImpl
 *
 * Manages the full task lifecycle (State Diagram):
 *   CREATED → NOTIFIED → ACKNOWLEDGED → IN_PROGRESS
 *   → PARTS_NEEDED / PAUSED → QUALITY_CHECK → COMPLETED / REOPENED
 *
 * STATE MACHINE: validateTransition() enforces all allowed transitions.
 *   Invalid transitions throw InvalidStatusTransitionException immediately.
 *
 * Observer Pattern: fires on every state transition so Student and Warden
 *   receive notifications automatically via NotificationObserver.
 *
 * ROLE-BASED SAFETY: Only the assigned staff member can update their task.
 *   Enforced at service layer (not just at route level).
 *
 * SRP: Only task state management. Complaint lifecycle is in ComplaintServiceImpl.
 *
 * SINGLETON: @Service = Spring-managed singleton bean.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MaintenanceTaskServiceImpl implements MaintenanceTaskService {

    private final MaintenanceTaskRepository taskRepo;
    private final MaintenanceStaffRepository staffRepo;
    private final ComplaintRepository complaintRepo;
    private final EventPublisher eventPublisher;

    /** Maps task status → observer event (avoids if-else chains) */
    private static final Map<MaintenanceTask.TaskStatus, HmsEvent> STATUS_EVENT_MAP = Map.of(
            MaintenanceTask.TaskStatus.ACKNOWLEDGED,  HmsEvent.TASK_ACKNOWLEDGED,
            MaintenanceTask.TaskStatus.IN_PROGRESS,   HmsEvent.TASK_IN_PROGRESS,
            MaintenanceTask.TaskStatus.PARTS_NEEDED,  HmsEvent.TASK_ON_HOLD,
            MaintenanceTask.TaskStatus.PAUSED,        HmsEvent.TASK_ON_HOLD,
            MaintenanceTask.TaskStatus.QUALITY_CHECK, HmsEvent.TASK_QUALITY_CHECK,
            MaintenanceTask.TaskStatus.COMPLETED,     HmsEvent.TASK_COMPLETED,
            MaintenanceTask.TaskStatus.REOPENED,      HmsEvent.TASK_REOPENED
    );

    @Override
    public MaintenanceTaskResponseDTO getTaskById(Long id) {
        return toResponse(getTask(id));
    }

    @Override
    public MaintenanceTaskResponseDTO getTaskByIdForStaff(Long id, String staffUsername) {
        MaintenanceTask task = getTask(id);
        MaintenanceStaff staff = staffRepo.findByUsername(staffUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + staffUsername));
        
        // SECURITY FIX: Staff can only view their own assigned tasks
        if (!task.getAssignedTo().getId().equals(staff.getId())) {
            throw new UnauthorizedAccessException(
                    "You are not assigned to task #" + id 
                    + ". Only the assigned staff member can view it.");
        }
        
        return toResponse(task);
    }

    @Override
    public List<MaintenanceTaskResponseDTO> getMyTasks(String username) {
        MaintenanceStaff staff = staffRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + username));
        log.info("[GetMyTasks] Staff: {} (ID: {})", staff.getFullName(), staff.getId());
        
        List<MaintenanceTask> myTasks = taskRepo.findByAssignedTo(staff);
        log.info("[GetMyTasks] Found {} tasks assigned to {}", myTasks.size(), staff.getFullName());
        myTasks.forEach(t -> log.info("[GetMyTasks]   - Task #{}: Complaint '{}' | Status: {}", 
            t.getId(), t.getComplaint().getTitle(), t.getStatus()));
        
        return myTasks.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<MaintenanceTaskResponseDTO> getTasksByStatus(String status) {
        MaintenanceTask.TaskStatus ts;
        try {
            ts = MaintenanceTask.TaskStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unknown task status: " + status);
        }
        return taskRepo.findByStatus(ts).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<MaintenanceTaskResponseDTO> getAllTasks() {
        return taskRepo.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Staff updates their task status through the state machine.
     *
     * ROLE-BASED SAFETY: Verified at service layer — only the assigned
     * staff member can update their own task.
     *
     * AUDIT: acknowledgedAt and completedAt are stamped automatically.
     * OBSERVER: fires on every transition.
     */
    @Override
    @Transactional
    public MaintenanceTaskResponseDTO updateTaskStatus(Long id, String staffUsername,
                                                    UpdateTaskStatusRequestDTO req) {
        MaintenanceTask task = getTask(id);

        // ROLE-BASED SAFETY: Verify this staff member owns the task
        if (!task.getAssignedTo().getUsername().equals(staffUsername)) {
            throw new UnauthorizedAccessException(
                    "You are not assigned to task #" + id + ". Only the assigned staff can update it.");
        }

        MaintenanceTask.TaskStatus newStatus;
        try {
            newStatus = MaintenanceTask.TaskStatus.valueOf(req.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusTransitionException("Unknown task status: " + req.getStatus());
        }

        // STATE MACHINE: validate the transition is allowed
        validateTransition(task.getStatus(), newStatus);

        task.setStatus(newStatus);
        if (req.getWorkNotes() != null) task.setWorkNotes(req.getWorkNotes());
        if (req.getQualityCheckRemarks() != null) task.setQualityCheckRemarks(req.getQualityCheckRemarks());

        // AUDIT: stamp relevant timestamps
        if (newStatus == MaintenanceTask.TaskStatus.ACKNOWLEDGED) {
            task.setAcknowledgedAt(LocalDateTime.now());
        }
        if (newStatus == MaintenanceTask.TaskStatus.COMPLETED) {
            task.setCompletedAt(LocalDateTime.now());
            // Mark the related complaint as RESOLVED (cascade intent)
            Complaint complaint = task.getComplaint();
            complaint.setStatus(Complaint.ComplaintStatus.RESOLVED);
            complaintRepo.save(complaint);
        }

        MaintenanceTask saved = taskRepo.save(task);

        // Observer: notify student + warden + staff member
        HmsEvent event = STATUS_EVENT_MAP.getOrDefault(newStatus, HmsEvent.TASK_IN_PROGRESS);
        Long studentId = task.getComplaint().getStudent().getId();
        Long wardenId  = task.getAssignedBy().getId();
        Long staffId   = task.getAssignedTo().getId();

        // Notify student and warden
        eventPublisher.publish(event, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(studentId)
                .secondaryRecipientId(wardenId)
                .message("Task #" + id + " for '" + task.getComplaint().getTitle()
                        + "' is now: " + newStatus.name())
                .referenceType("TASK")
                .build());

        // Notify staff member of their own status update
        eventPublisher.publish(event, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(staffId)
                .message("Your task #" + id + " '" + task.getComplaint().getTitle()
                        + "' is now: " + newStatus.name())
                .referenceType("TASK")
                .build());

        log.info("[Task] #{} → {} by {}", id, newStatus, staffUsername);
        return toResponse(saved);
    }

    // ── State machine guard ──────────────────────────────────

    /**
     * Enforces the allowed task state transitions.
     *
     * STATE MACHINE (from UML State Diagram):
     *   CREATED       → NOTIFIED | ACKNOWLEDGED
     *   NOTIFIED      → ACKNOWLEDGED
     *   ACKNOWLEDGED  → IN_PROGRESS
     *   IN_PROGRESS   → PARTS_NEEDED | PAUSED | QUALITY_CHECK
     *   PARTS_NEEDED  → IN_PROGRESS
     *   PAUSED        → IN_PROGRESS
     *   QUALITY_CHECK → COMPLETED | REOPENED
     *   REOPENED      → IN_PROGRESS
     *   COMPLETED     → (terminal — no further transitions)
     *
     * @throws InvalidStatusTransitionException if the transition is not allowed
     */
    private void validateTransition(MaintenanceTask.TaskStatus from, MaintenanceTask.TaskStatus to) {
        boolean valid = switch (from) {
            case CREATED       -> to == MaintenanceTask.TaskStatus.ACKNOWLEDGED
                               || to == MaintenanceTask.TaskStatus.NOTIFIED;
            case NOTIFIED      -> to == MaintenanceTask.TaskStatus.ACKNOWLEDGED;
            case ACKNOWLEDGED  -> to == MaintenanceTask.TaskStatus.IN_PROGRESS;
            case IN_PROGRESS   -> to == MaintenanceTask.TaskStatus.PARTS_NEEDED
                               || to == MaintenanceTask.TaskStatus.PAUSED
                               || to == MaintenanceTask.TaskStatus.QUALITY_CHECK;
            case PARTS_NEEDED,
                 PAUSED        -> to == MaintenanceTask.TaskStatus.IN_PROGRESS;
            case QUALITY_CHECK -> to == MaintenanceTask.TaskStatus.COMPLETED
                               || to == MaintenanceTask.TaskStatus.REOPENED;
            case REOPENED      -> to == MaintenanceTask.TaskStatus.IN_PROGRESS;
            case COMPLETED     -> false;   // Terminal state — no further transitions allowed
        };

        if (!valid) {
            throw new InvalidStatusTransitionException(
                    "Invalid task status transition: " + from + " → " + to
                    + ". This transition is not permitted by the task lifecycle rules.");
        }
    }

    // ── Mapping ──────────────────────────────────────────────

    private MaintenanceTaskResponseDTO toResponse(MaintenanceTask t) {
        Complaint c = t.getComplaint();
        return MaintenanceTaskResponseDTO.builder()
                .id(t.getId())
                .complaintId(c.getId())
                .complaintTitle(c.getTitle())
                .complaintCategory(c.getCategory().name())
                .location(c.getLocation())
                .assignedToName(t.getAssignedTo().getFullName())
                .assignedToId(t.getAssignedTo().getId())
                .assignedByName(t.getAssignedBy().getFullName())
                .status(t.getStatus().name())
                .workNotes(t.getWorkNotes())
                .qualityCheckRemarks(t.getQualityCheckRemarks())
                .acknowledgedAt(t.getAcknowledgedAt())
                .completedAt(t.getCompletedAt())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }

    private MaintenanceTask getTask(Long id) {
        return taskRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance task not found: " + id));
    }
}
