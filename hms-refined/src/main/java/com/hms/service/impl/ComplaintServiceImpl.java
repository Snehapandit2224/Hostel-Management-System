package com.hms.service.impl;

import com.hms.dto.request.AssignTaskRequestDTO;
import com.hms.dto.request.ComplaintRequestDTO;
import com.hms.dto.request.ValidateComplaintRequestDTO;
import com.hms.dto.response.ComplaintResponseDTO;
import com.hms.entity.*;
import com.hms.exception.*;
import com.hms.observer.EventPayload;
import com.hms.observer.EventPublisher;
import com.hms.observer.HmsEvent;
import com.hms.repository.*;
import com.hms.service.ComplaintService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ComplaintServiceImpl
 *
 * Full complaint lifecycle (UML Activity Diagram 3 + State Diagram 3):
 *   Student raises → Warden validates → Warden assigns to staff
 *   → Staff updates → Resolved
 *
 * UML Fix: All steps are system-driven API calls (no offline steps).
 *
 * Observer Pattern: every status change fires an event that
 * NotificationObserver turns into a persisted notification.
 *
 * SRP: Complaint lifecycle management only. Task management is
 * in MaintenanceTaskServiceImpl (Low Coupling fix).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepo;
    private final StudentRepository studentRepo;
    private final WardenRepository wardenRepo;
    private final MaintenanceStaffRepository staffRepo;
    private final MaintenanceTaskRepository taskRepo;
    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public ComplaintResponseDTO raiseComplaint(String username, ComplaintRequestDTO req) {
        Student student = getStudent(username);

        Complaint c = new Complaint();
        c.setStudent(student);
        c.setTitle(req.getTitle());
        c.setDescription(req.getDescription());
        c.setCategory(Complaint.ComplaintCategory.valueOf(req.getCategory().toUpperCase()));
        c.setPriority(req.getPriority() != null
                ? Complaint.Priority.valueOf(req.getPriority().toUpperCase())
                : Complaint.Priority.MEDIUM);
        c.setLocation(req.getLocation());
        c.setStatus(Complaint.ComplaintStatus.NEW);

        Complaint saved = complaintRepo.save(c);

        // Observer: notify student that complaint was received
        eventPublisher.publish(HmsEvent.COMPLAINT_RAISED, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(student.getId())
                .message("Your complaint #" + saved.getId() + " '" + saved.getTitle() + "' has been submitted.")
                .referenceType("COMPLAINT")
                .build());

        log.info("[Complaint] Raised by {} : #{} - {}", username, saved.getId(), saved.getTitle());
        return toResponse(saved);
    }

    @Override
    public ComplaintResponseDTO getComplaintById(Long id, String studentUsername) {
        Complaint complaint = getComplaint(id);
        Student student = getStudent(studentUsername);
        
        // SECURITY FIX: Verify student owns this complaint
        if (!complaint.getStudent().getId().equals(student.getId())) {
            throw new UnauthorizedAccessException(
                    "You do not have permission to access this complaint. "
                    + "Complaint belongs to student: " + complaint.getStudent().getUsername());
        }
        
        return toResponse(complaint);
    }

    @Override
    public List<ComplaintResponseDTO> getMyComplaints(String username) {
        Student student = getStudent(username);
        return complaintRepo.findByStudentOrderByCreatedAtDesc(student)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<ComplaintResponseDTO> getComplaintsByStatus(String status) {
        return complaintRepo.findByStatus(Complaint.ComplaintStatus.valueOf(status.toUpperCase()))
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<ComplaintResponseDTO> getAllComplaints() {
        return complaintRepo.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Warden validates or rejects a complaint.
     * State: NEW / UNDER_VALIDATION → ASSIGNED (if validated) or REJECTED
     */
    @Override
    @Transactional
    public ComplaintResponseDTO validateComplaint(Long id, String wardenUsername,
                                               ValidateComplaintRequestDTO req) {
        Complaint complaint = getComplaint(id);
        Warden warden = getWarden(wardenUsername);

        if (complaint.getStatus() != Complaint.ComplaintStatus.NEW
                && complaint.getStatus() != Complaint.ComplaintStatus.UNDER_VALIDATION) {
            throw new InvalidStatusTransitionException(
                    "Cannot validate complaint in status: " + complaint.getStatus());
        }

        complaint.setValidatedBy(warden);
        complaint.setValidatedAt(LocalDateTime.now());

        if (req.getPriority() != null) {
            complaint.setPriority(Complaint.Priority.valueOf(req.getPriority().toUpperCase()));
        }

        String decision = req.getDecision().toUpperCase();
        HmsEvent event;
        String msg;

        if ("VALIDATED".equals(decision)) {
            complaint.setStatus(Complaint.ComplaintStatus.UNDER_VALIDATION);
            event = HmsEvent.COMPLAINT_VALIDATED;
            msg = "Your complaint #" + id + " has been validated by the warden. Awaiting assignment.";
        } else if ("REJECTED".equals(decision)) {
            complaint.setStatus(Complaint.ComplaintStatus.REJECTED);
            complaint.setRejectionReason(req.getRejectionReason());
            event = HmsEvent.COMPLAINT_REJECTED;
            msg = "Your complaint #" + id + " was rejected. Reason: " + req.getRejectionReason();
        } else {
            throw new InvalidStatusTransitionException("Unknown decision: " + decision);
        }

        Complaint saved = complaintRepo.save(complaint);

        eventPublisher.publish(event, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(complaint.getStudent().getId())
                .message(msg)
                .referenceType("COMPLAINT")
                .build());

        return toResponse(saved);
    }

    /**
     * Warden assigns a validated complaint to a maintenance staff member.
     * Creates a MaintenanceTask record (task lifecycle tracked separately).
     * State: UNDER_VALIDATION → ASSIGNED
     */
    @Override
    @Transactional
    public ComplaintResponseDTO assignToStaff(Long complaintId, String wardenUsername,
                                           AssignTaskRequestDTO req) {
        log.info("[Assign] Starting assignment for complaint #{} by warden: {}", complaintId, wardenUsername);
        
        Complaint complaint = getComplaint(complaintId);
        log.info("[Assign] Complaint status: {}", complaint.getStatus());
        
        Warden warden = getWarden(wardenUsername);
        log.info("[Assign] Warden found: {} (ID: {})", warden.getFullName(), warden.getId());

        if (complaint.getStatus() != Complaint.ComplaintStatus.UNDER_VALIDATION) {
            throw new InvalidStatusTransitionException(
                    "Complaint must be UNDER_VALIDATION before assignment. Current: " + complaint.getStatus());
        }

        MaintenanceStaff staff = staffRepo.findById(req.getStaffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + req.getStaffId()));
        log.info("[Assign] Staff found: {} (ID: {})", staff.getFullName(), staff.getId());

        // Create maintenance task
        MaintenanceTask task = new MaintenanceTask();
        task.setComplaint(complaint);
        task.setAssignedTo(staff);
        task.setAssignedBy(warden);
        task.setStatus(MaintenanceTask.TaskStatus.CREATED);
        log.info("[Assign] Task created, saving...");
        taskRepo.save(task);
        log.info("[Assign] Task saved with ID: {}", task.getId());

        complaint.setStatus(Complaint.ComplaintStatus.ASSIGNED);
        Complaint saved = complaintRepo.save(complaint);
        log.info("[Assign] Complaint updated to ASSIGNED");

        // Notify staff of new task
        log.info("[Assign] Publishing event for task creation...");
        eventPublisher.publish(HmsEvent.TASK_CREATED, EventPayload.builder()
                .entityId(task.getId())
                .recipientId(staff.getId())
                .secondaryRecipientId(complaint.getStudent().getId())
                .message("Task assigned: " + complaint.getTitle() + " at " + complaint.getLocation())
                .referenceType("TASK")
                .build());

        log.info("[Complaint] #{} assigned to staff {}", complaintId, staff.getFullName());
        return toResponse(saved);
    }

    // ── Mapping ──────────────────────────────────────────────

    private ComplaintResponseDTO toResponse(Complaint c) {
        return ComplaintResponseDTO.builder()
                .id(c.getId())
                .studentId(c.getStudent().getId())
                .studentName(c.getStudent().getFullName())
                .title(c.getTitle())
                .description(c.getDescription())
                .category(c.getCategory().name())
                .priority(c.getPriority().name())
                .status(c.getStatus().name())
                .location(c.getLocation())
                .validatedByName(c.getValidatedBy() != null ? c.getValidatedBy().getFullName() : null)
                .validatedAt(c.getValidatedAt())
                .rejectionReason(c.getRejectionReason())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    private Complaint getComplaint(Long id) {
        return complaintRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + id));
    }

    private Student getStudent(String username) {
        return studentRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + username));
    }

    private Warden getWarden(String username) {
        return wardenRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Warden not found: " + username));
    }
}
