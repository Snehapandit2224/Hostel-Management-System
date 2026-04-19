package com.hms.service;

import com.hms.dto.request.BusPassApplicationRequestDTO;
import com.hms.dto.request.BusPassReviewRequestDTO;
import com.hms.entity.*;
import com.hms.exception.DuplicateApplicationException;
import com.hms.exception.InvalidStatusTransitionException;
import com.hms.exception.UnauthorizedAccessException;
import com.hms.observer.EventPublisher;
import com.hms.repository.*;
import com.hms.service.impl.BusPassServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Bus Pass Service.
 *
 * Verifies:
 *   1. Cannot apply with PENDING bus pass already active
 *   2. Cannot apply with APPROVED bus pass already active
 *   3. Admin approves: generates pass number, sets APPROVED status
 *   4. Admin rejects: sets REJECTED status, fires observer
 *   5. Non-PENDING bus pass cannot be reviewed
 *   6. Student can only cancel their own bus pass
 *   7. Already cancelled bus pass cannot be cancelled again
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Bus Pass Service — Apply/Approve/Reject Behaviour")
class BusPassServiceTest {

    @Mock private BusPassRepository busPassRepo;
    @Mock private StudentRepository studentRepo;
    @Mock private AdminRepository adminRepo;
    @Mock private BusRepository busRepo;
    @Mock private EventPublisher eventPublisher;
    @Mock private BusService busService;

    @InjectMocks
    private BusPassServiceImpl busPassService;

    private Student student;
    private Admin admin;
    private Bus bus;
    private BusRoute route;
    private BusPass pendingPass;
    private BusPass approvedPass;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId(1L);
        student.setUsername("student1");
        student.setFullName("Test Student");
        student.setUsn("PES1UG23CS001");
        student.setRole(User.Role.STUDENT);
        student.setActive(true);

        admin = new Admin();
        admin.setId(5L);
        admin.setUsername("admin");
        admin.setFullName("System Admin");
        admin.setRole(User.Role.ADMIN);
        admin.setActive(true);

        route = new BusRoute();
        route.setId(100L);
        route.setRouteCode("400E");
        route.setRouteName("Silk Board ↔ PES University");
        route.setFromStop("Silk Board Junction");
        route.setToStop("PES University, RR Nagar");
        route.setEstimatedDuration("40 mins");
        route.setActive(true);

        bus = new Bus();
        bus.setId(200L);
        bus.setBusRoute(route);
        bus.setBusNumber("KA-01-AB-4001");
        bus.setCapacity(45);
        bus.setOccupiedSeats(0);
        bus.setActive(true);

        pendingPass = new BusPass();
        pendingPass.setId(10L);
        pendingPass.setStudent(student);
        pendingPass.setBus(bus);
        pendingPass.setValidFrom(LocalDate.now());
        pendingPass.setValidTo(LocalDate.now().plusMonths(6));
        pendingPass.setStatus(BusPass.BusPassStatus.PENDING);

        approvedPass = new BusPass();
        approvedPass.setId(11L);
        approvedPass.setStudent(student);
        approvedPass.setBus(bus);
        approvedPass.setStatus(BusPass.BusPassStatus.APPROVED);
        approvedPass.setPassNumber("BP-ABCD1234");
    }

    // ── Test 1: Cannot apply with PENDING pass ────────────────

    @Test
    @DisplayName("Apply fails when student already has a PENDING bus pass")
    void shouldThrowWhenPendingPassExists() {
        when(studentRepo.findByUsername("student1")).thenReturn(Optional.of(student));
        when(busRepo.findById(200L)).thenReturn(Optional.of(bus));
        when(busPassRepo.existsByStudentAndStatus(student, BusPass.BusPassStatus.PENDING))
                .thenReturn(true);

        BusPassApplicationRequestDTO req = makeRequest();

        assertThatThrownBy(() -> busPassService.applyForBusPass("student1", req))
                .isInstanceOf(DuplicateApplicationException.class)
                .hasMessageContaining("pending bus pass");
    }

    // ── Test 2: Cannot apply with APPROVED pass ───────────────

    @Test
    @DisplayName("Apply fails when student already has an APPROVED (active) bus pass")
    void shouldThrowWhenApprovedPassExists() {
        when(studentRepo.findByUsername("student1")).thenReturn(Optional.of(student));
        when(busRepo.findById(200L)).thenReturn(Optional.of(bus));
        when(busPassRepo.existsByStudentAndStatus(student, BusPass.BusPassStatus.PENDING))
                .thenReturn(false);
        when(busPassRepo.existsByStudentAndStatus(student, BusPass.BusPassStatus.APPROVED))
                .thenReturn(true);

        BusPassApplicationRequestDTO req = makeRequest();

        assertThatThrownBy(() -> busPassService.applyForBusPass("student1", req))
                .isInstanceOf(DuplicateApplicationException.class)
                .hasMessageContaining("active bus pass");
    }

    // ── Test 3: Admin approves — pass number generated ────────

    @Test
    @DisplayName("Approve: sets status APPROVED and generates a pass number")
    void shouldApproveAndGeneratePassNumber() {
        when(busPassRepo.findById(10L)).thenReturn(Optional.of(pendingPass));
        when(adminRepo.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(busPassRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doNothing().when(eventPublisher).publish(any(), any());

        BusPassReviewRequestDTO req = new BusPassReviewRequestDTO();
        req.setDecision("APPROVED");
        req.setRemarks("Approved after document verification");

        var response = busPassService.reviewBusPass(10L, "admin", req);

        assertThat(response.getStatus()).isEqualTo("APPROVED");
        assertThat(response.getPassNumber()).isNotBlank();
        assertThat(response.getPassNumber()).startsWith("BP-");
        verify(eventPublisher).publish(any(), any());
        verify(busService, never()).allocateSeat(anyLong());
    }

    // ── Test 4: Admin rejects ─────────────────────────────────

    @Test
    @DisplayName("Reject: sets status REJECTED and fires observer")
    void shouldRejectAndFireObserver() {
        when(busPassRepo.findById(10L)).thenReturn(Optional.of(pendingPass));
        when(adminRepo.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(busPassRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doNothing().when(busService).releaseSeat(200L);
        doNothing().when(eventPublisher).publish(any(), any());

        BusPassReviewRequestDTO req = new BusPassReviewRequestDTO();
        req.setDecision("REJECTED");
        req.setRemarks("Documents incomplete");

        var response = busPassService.reviewBusPass(10L, "admin", req);

        assertThat(response.getStatus()).isEqualTo("REJECTED");
        assertThat(response.getPassNumber()).isNull();
        verify(eventPublisher).publish(any(), any());
        verify(busService).releaseSeat(200L);
    }

    // ── Test 5: Non-PENDING pass cannot be reviewed ───────────

    @Test
    @DisplayName("Review fails when bus pass is not in PENDING state")
    void shouldThrowWhenPassNotPending() {
        when(busPassRepo.findById(11L)).thenReturn(Optional.of(approvedPass));
        when(adminRepo.findByUsername("admin")).thenReturn(Optional.of(admin));

        BusPassReviewRequestDTO req = new BusPassReviewRequestDTO();
        req.setDecision("APPROVED");

        assertThatThrownBy(() -> busPassService.reviewBusPass(11L, "admin", req))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("PENDING");
    }

    // ── Test 6: Student can only cancel own pass ──────────────

    @Test
    @DisplayName("Cancel fails when student tries to cancel another student's bus pass")
    void shouldThrowWhenCancellingAnotherStudentPass() {
        when(busPassRepo.findById(10L)).thenReturn(Optional.of(pendingPass));
        // pendingPass belongs to "student1", not "student2"

        assertThatThrownBy(() -> busPassService.cancelBusPass(10L, "student2"))
                .isInstanceOf(UnauthorizedAccessException.class)
                .hasMessageContaining("only cancel your own");
    }

    // ── Test 7: Already cancelled pass ───────────────────────

    @Test
    @DisplayName("Cancel fails when bus pass is already CANCELLED")
    void shouldThrowWhenPassAlreadyCancelled() {
        pendingPass.setStatus(BusPass.BusPassStatus.CANCELLED);
        when(busPassRepo.findById(10L)).thenReturn(Optional.of(pendingPass));

        assertThatThrownBy(() -> busPassService.cancelBusPass(10L, "student1"))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("already cancelled");
    }

    // ── Helper ────────────────────────────────────────────────

    private BusPassApplicationRequestDTO makeRequest() {
        BusPassApplicationRequestDTO req = new BusPassApplicationRequestDTO();
        req.setBusId(200L);
        req.setValidFrom(LocalDate.now());
        req.setValidTo(LocalDate.now().plusMonths(6));
        return req;
    }
}
