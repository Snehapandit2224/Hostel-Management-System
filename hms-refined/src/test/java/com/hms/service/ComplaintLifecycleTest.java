package com.hms.service;

import com.hms.dto.request.AssignTaskRequestDTO;
import com.hms.dto.request.ComplaintRequestDTO;
import com.hms.dto.request.UpdateTaskStatusRequestDTO;
import com.hms.dto.request.ValidateComplaintRequestDTO;
import com.hms.entity.*;
import com.hms.exception.InvalidStatusTransitionException;
import com.hms.exception.UnauthorizedAccessException;
import com.hms.observer.EventPublisher;
import com.hms.repository.*;
import com.hms.service.impl.ComplaintServiceImpl;
import com.hms.service.impl.MaintenanceTaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Complaint and Maintenance Task lifecycle state machines.
 *
 * Verifies:
 *   1. Complaint cannot be validated if not in NEW/UNDER_VALIDATION state
 *   2. Complaint cannot be assigned to staff before validation
 *   3. Task cannot skip state transitions (e.g. CREATED → COMPLETED invalid)
 *   4. Wrong staff member cannot update another's task
 *   5. Task completion marks complaint as RESOLVED
 *   6. Observer is fired on every state change
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Complaint & Task Lifecycle — State Machine Tests")
class ComplaintLifecycleTest {

    // ── Complaint service mocks ───────────────────────────────
    @Mock private ComplaintRepository complaintRepo;
    @Mock private StudentRepository studentRepo;
    @Mock private WardenRepository wardenRepo;
    @Mock private MaintenanceStaffRepository staffRepo;
    @Mock private MaintenanceTaskRepository taskRepo;
    @Mock private EventPublisher eventPublisher;

    @InjectMocks
    private ComplaintServiceImpl complaintService;

    // ── Task service (separate InjectMocks block) ─────────────
    @Mock private ComplaintRepository taskComplaintRepo;

    private MaintenanceTaskServiceImpl taskService;

    private Student student;
    private Warden warden;
    private MaintenanceStaff staff;
    private Complaint newComplaint;
    private Complaint underValidationComplaint;
    private Complaint assignedComplaint;
    private MaintenanceTask task;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId(1L);
        student.setUsername("student1");
        student.setFullName("Test Student");
        student.setUsn("PES1UG23CS001");
        student.setRole(User.Role.STUDENT);
        student.setActive(true);

        warden = new Warden();
        warden.setId(10L);
        warden.setUsername("warden1");
        warden.setFullName("Dr. Warden");
        warden.setRole(User.Role.WARDEN);
        warden.setActive(true);

        staff = new MaintenanceStaff();
        staff.setId(20L);
        staff.setUsername("staff1");
        staff.setFullName("Suresh Electrician");
        staff.setRole(User.Role.MAINTENANCE_STAFF);
        staff.setActive(true);

        newComplaint = new Complaint();
        newComplaint.setId(100L);
        newComplaint.setStudent(student);
        newComplaint.setTitle("Light not working");
        newComplaint.setCategory(Complaint.ComplaintCategory.ELECTRICAL);
        newComplaint.setPriority(Complaint.Priority.HIGH);
        newComplaint.setStatus(Complaint.ComplaintStatus.NEW);
        newComplaint.setLocation("Room A-101");

        underValidationComplaint = new Complaint();
        underValidationComplaint.setId(101L);
        underValidationComplaint.setStudent(student);
        underValidationComplaint.setTitle("Water leak");
        underValidationComplaint.setCategory(Complaint.ComplaintCategory.PLUMBING);
        underValidationComplaint.setPriority(Complaint.Priority.URGENT);
        underValidationComplaint.setStatus(Complaint.ComplaintStatus.UNDER_VALIDATION);
        underValidationComplaint.setValidatedBy(warden);
        underValidationComplaint.setLocation("Room B-102");

        assignedComplaint = new Complaint();
        assignedComplaint.setId(102L);
        assignedComplaint.setStudent(student);
        assignedComplaint.setTitle("Fan broken");
        assignedComplaint.setCategory(Complaint.ComplaintCategory.ELECTRICAL);
        assignedComplaint.setPriority(Complaint.Priority.MEDIUM);
        assignedComplaint.setStatus(Complaint.ComplaintStatus.ASSIGNED);
        assignedComplaint.setLocation("Room A-102");

        task = new MaintenanceTask();
        task.setId(200L);
        task.setComplaint(assignedComplaint);
        task.setAssignedTo(staff);
        task.setAssignedBy(warden);
        task.setStatus(MaintenanceTask.TaskStatus.ACKNOWLEDGED);

        // Build task service with shared mocks
        taskService = new MaintenanceTaskServiceImpl(taskRepo, staffRepo, complaintRepo, eventPublisher);
    }

    // ── Complaint validation tests ────────────────────────────

    @Test
    @DisplayName("Complaint validation fails when already in ASSIGNED state")
    void shouldRejectValidationOfAssignedComplaint() {
        when(complaintRepo.findById(102L)).thenReturn(Optional.of(assignedComplaint));
        when(wardenRepo.findByUsername("warden1")).thenReturn(Optional.of(warden));

        ValidateComplaintRequestDTO req = new ValidateComplaintRequestDTO();
        req.setDecision("VALIDATED");

        assertThatThrownBy(() -> complaintService.validateComplaint(102L, "warden1", req))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("ASSIGNED");
    }

    @Test
    @DisplayName("Complaint assignment fails when not in UNDER_VALIDATION state")
    void shouldRejectAssignmentOfNewComplaint() {
        when(complaintRepo.findById(100L)).thenReturn(Optional.of(newComplaint));
        when(wardenRepo.findByUsername("warden1")).thenReturn(Optional.of(warden));

        AssignTaskRequestDTO req = new AssignTaskRequestDTO();
        req.setStaffId(20L);

        assertThatThrownBy(() -> complaintService.assignToStaff(100L, "warden1", req))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("UNDER_VALIDATION");
    }

    @Test
    @DisplayName("Complaint validation succeeds for NEW complaint with VALIDATED decision")
    void shouldValidateNewComplaint() {
        when(complaintRepo.findById(100L)).thenReturn(Optional.of(newComplaint));
        when(wardenRepo.findByUsername("warden1")).thenReturn(Optional.of(warden));
        when(complaintRepo.save(any())).thenReturn(newComplaint);
        doNothing().when(eventPublisher).publish(any(), any());

        ValidateComplaintRequestDTO req = new ValidateComplaintRequestDTO();
        req.setDecision("VALIDATED");

        var response = complaintService.validateComplaint(100L, "warden1", req);
        assertThat(response).isNotNull();
        verify(complaintRepo).save(argThat(c ->
                c.getStatus() == Complaint.ComplaintStatus.UNDER_VALIDATION
                && c.getValidatedBy() != null
                && c.getValidatedAt() != null));
    }

    // ── Task state machine tests ──────────────────────────────

    @Test
    @DisplayName("Task cannot skip from ACKNOWLEDGED directly to COMPLETED")
    void shouldRejectInvalidTaskTransition_AcknowledgedToCompleted() {
        when(taskRepo.findById(200L)).thenReturn(Optional.of(task));

        UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO();
        req.setStatus("COMPLETED");

        assertThatThrownBy(() -> taskService.updateTaskStatus(200L, "staff1", req))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("ACKNOWLEDGED")
                .hasMessageContaining("COMPLETED");
    }

    @Test
    @DisplayName("Task cannot skip from CREATED directly to IN_PROGRESS")
    void shouldRejectInvalidTaskTransition_CreatedToInProgress() {
        task.setStatus(MaintenanceTask.TaskStatus.CREATED);
        when(taskRepo.findById(200L)).thenReturn(Optional.of(task));

        UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO();
        req.setStatus("IN_PROGRESS");

        assertThatThrownBy(() -> taskService.updateTaskStatus(200L, "staff1", req))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    @DisplayName("Wrong staff member cannot update another's task")
    void shouldRejectUnauthorizedTaskUpdate() {
        when(taskRepo.findById(200L)).thenReturn(Optional.of(task));

        UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO();
        req.setStatus("IN_PROGRESS");

        assertThatThrownBy(() -> taskService.updateTaskStatus(200L, "staff2_different", req))
                .isInstanceOf(UnauthorizedAccessException.class)
                .hasMessageContaining("not assigned to task");
    }

    @Test
    @DisplayName("Task ACKNOWLEDGED → IN_PROGRESS is a valid transition")
    void shouldAllowValidTaskTransition_AcknowledgedToInProgress() {
        when(taskRepo.findById(200L)).thenReturn(Optional.of(task));
        when(taskRepo.save(any())).thenReturn(task);
        doNothing().when(eventPublisher).publish(any(), any());

        UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO();
        req.setStatus("IN_PROGRESS");
        req.setWorkNotes("Started electrical inspection");

        var response = taskService.updateTaskStatus(200L, "staff1", req);
        assertThat(response).isNotNull();
        verify(taskRepo).save(argThat(t -> t.getStatus() == MaintenanceTask.TaskStatus.IN_PROGRESS));
    }

    @Test
    @DisplayName("Task QUALITY_CHECK → COMPLETED marks complaint as RESOLVED")
    void shouldMarkComplaintResolvedOnTaskCompletion() {
        task.setStatus(MaintenanceTask.TaskStatus.QUALITY_CHECK);
        when(taskRepo.findById(200L)).thenReturn(Optional.of(task));
        when(taskRepo.save(any())).thenReturn(task);
        when(complaintRepo.save(any())).thenReturn(assignedComplaint);
        doNothing().when(eventPublisher).publish(any(), any());

        UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO();
        req.setStatus("COMPLETED");
        req.setQualityCheckRemarks("Issue resolved successfully");

        taskService.updateTaskStatus(200L, "staff1", req);

        verify(complaintRepo).save(argThat(c ->
                c.getStatus() == Complaint.ComplaintStatus.RESOLVED));
        verify(taskRepo).save(argThat(t ->
                t.getStatus() == MaintenanceTask.TaskStatus.COMPLETED
                && t.getCompletedAt() != null));
    }

    @Test
    @DisplayName("Observer fires on every task state transition")
    void shouldFireObserverOnEveryTaskTransition() {
        when(taskRepo.findById(200L)).thenReturn(Optional.of(task));
        when(taskRepo.save(any())).thenReturn(task);
        doNothing().when(eventPublisher).publish(any(), any());

        UpdateTaskStatusRequestDTO req = new UpdateTaskStatusRequestDTO();
        req.setStatus("IN_PROGRESS");

        taskService.updateTaskStatus(200L, "staff1", req);

        verify(eventPublisher, times(1)).publish(any(), any());
    }
}
