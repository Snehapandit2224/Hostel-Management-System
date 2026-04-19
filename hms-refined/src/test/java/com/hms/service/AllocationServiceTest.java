package com.hms.service;

import com.hms.dto.request.ApplicationReviewRequestDTO;
import com.hms.dto.request.HostelApplicationRequestDTO;
import com.hms.dto.response.ApplicationResponseDTO;
import com.hms.entity.*;
import com.hms.exception.AllocationException;
import com.hms.exception.DuplicateApplicationException;
import com.hms.exception.InvalidStatusTransitionException;
import com.hms.observer.EventPublisher;
import com.hms.repository.*;
import com.hms.service.impl.ApplicationServiceImpl;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the Room/Bed Allocation subsystem.
 *
 * Tests verify that the service layer is the ONLY place where
 * allocation constraints are enforced (GRASP Controller principle).
 *
 * Critical flows covered:
 *   1. Cannot assign an already OCCUPIED bed
 *   2. Cannot assign a bed from a different room
 *   3. Student with existing allocation cannot get a second bed
 *   4. Room at full capacity rejects allocation
 *   5. Application must be APPROVED/WAITLISTED before allocation
 *   6. Duplicate active application is rejected
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Allocation Service — Critical Business Rules")
class AllocationServiceTest {

    @Mock private HostelApplicationRepository applicationRepo;
    @Mock private StudentRepository studentRepo;
    @Mock private WardenRepository wardenRepo;
    @Mock private RoomRepository roomRepo;
    @Mock private BedRepository bedRepo;
    @Mock private FeePaymentRepository feePaymentRepo;
    @Mock private EventPublisher eventPublisher;

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    private Student student;
    private Warden warden;
    private Room room;
    private Bed availableBed;
    private Bed occupiedBed;
    private HostelApplication approvedApp;

    @BeforeEach
    void setUp() {
        // Build test fixtures
        student = new Student();
        student.setId(1L);
        student.setUsername("student1");
        student.setFullName("Test Student");
        student.setUsn("PES1UG23CS001");
        student.setRole(User.Role.STUDENT);
        student.setActive(true);
        student.setAllocatedBed(null);   // no bed yet

        warden = new Warden();
        warden.setId(10L);
        warden.setUsername("warden1");
        warden.setFullName("Dr. Warden");
        warden.setRole(User.Role.WARDEN);
        warden.setActive(true);

        room = new Room();
        room.setId(100L);
        room.setRoomNumber("A-101");
        room.setBlock("A");
        room.setCapacity(3);
        room.setRoomType(Room.RoomType.TRIPLE);
        room.setStatus(Room.RoomStatus.AVAILABLE);

        availableBed = new Bed();
        availableBed.setId(200L);
        availableBed.setBedLabel("B1");
        availableBed.setRoom(room);
        availableBed.setStatus(Bed.BedStatus.AVAILABLE);

        occupiedBed = new Bed();
        occupiedBed.setId(201L);
        occupiedBed.setBedLabel("B2");
        occupiedBed.setRoom(room);
        occupiedBed.setStatus(Bed.BedStatus.OCCUPIED);

        room.setBeds(List.of(availableBed, occupiedBed));

        approvedApp = new HostelApplication();
        approvedApp.setId(50L);
        approvedApp.setStudent(student);
        approvedApp.setStatus(HostelApplication.ApplicationStatus.APPROVED);
    }

    // ── Test 1: Cannot assign an OCCUPIED bed ─────────────────

    @Test
    @DisplayName("Allocation fails when target bed is already OCCUPIED")
    void shouldThrowWhenBedIsOccupied() {
        when(applicationRepo.findById(50L)).thenReturn(Optional.of(approvedApp));
        when(studentRepo.findByUsername("student1")).thenReturn(Optional.of(student));
        when(wardenRepo.findByUsername("warden1")).thenReturn(Optional.of(warden));
        when(roomRepo.findById(100L)).thenReturn(Optional.of(room));
        when(bedRepo.findById(201L)).thenReturn(Optional.of(occupiedBed));   // OCCUPIED bed

        assertThatThrownBy(() ->
                applicationService.allocateRoomAndBed(50L, 100L, 201L, "warden1"))
                .isInstanceOf(AllocationException.class)
                .hasMessageContaining("not available")
                .hasMessageContaining("OCCUPIED");
    }

    // ── Test 2: Bed must belong to the selected room ──────────

    @Test
    @DisplayName("Allocation fails when bed belongs to a different room")
    void shouldThrowWhenBedIsFromDifferentRoom() {
        Room otherRoom = new Room();
        otherRoom.setId(999L);
        otherRoom.setRoomNumber("B-101");
        otherRoom.setStatus(Room.RoomStatus.AVAILABLE);

        Bed bedFromOtherRoom = new Bed();
        bedFromOtherRoom.setId(300L);
        bedFromOtherRoom.setBedLabel("B1");
        bedFromOtherRoom.setRoom(otherRoom);    // Belongs to room 999, not 100
        bedFromOtherRoom.setStatus(Bed.BedStatus.AVAILABLE);

        when(applicationRepo.findById(50L)).thenReturn(Optional.of(approvedApp));
        when(roomRepo.findById(100L)).thenReturn(Optional.of(room));
        when(bedRepo.findById(300L)).thenReturn(Optional.of(bedFromOtherRoom));

        assertThatThrownBy(() ->
                applicationService.allocateRoomAndBed(50L, 100L, 300L, "warden1"))
                .isInstanceOf(AllocationException.class)
                .hasMessageContaining("does not belong to room");
    }

    // ── Test 3: Student cannot get a second active bed ────────

    @Test
    @DisplayName("Allocation fails when student already has a bed allocated")
    void shouldThrowWhenStudentAlreadyHasBed() {
        student.setAllocatedBed(availableBed);   // Already has a bed

        when(applicationRepo.findById(50L)).thenReturn(Optional.of(approvedApp));
        when(roomRepo.findById(100L)).thenReturn(Optional.of(room));

        assertThatThrownBy(() ->
                applicationService.allocateRoomAndBed(50L, 100L, 200L, "warden1"))
                .isInstanceOf(AllocationException.class)
                .hasMessageContaining("already has a bed allocated");
    }

    // ── Test 4: Room at full capacity ─────────────────────────

    @Test
    @DisplayName("Allocation fails when room has no available beds")
    void shouldThrowWhenRoomIsFull() {
        // All beds in room are occupied
        occupiedBed.setStatus(Bed.BedStatus.OCCUPIED);
        Bed anotherOccupied = new Bed();
        anotherOccupied.setStatus(Bed.BedStatus.OCCUPIED);
        room.setBeds(List.of(occupiedBed, anotherOccupied));
        room.setStatus(Room.RoomStatus.FULL);

        when(applicationRepo.findById(50L)).thenReturn(Optional.of(approvedApp));
        when(roomRepo.findById(100L)).thenReturn(Optional.of(room));

        assertThatThrownBy(() ->
                applicationService.allocateRoomAndBed(50L, 100L, 200L, "warden1"))
                .isInstanceOf(AllocationException.class)
                .hasMessageContaining("no available beds");
    }

    // ── Test 5: Application must be APPROVED/WAITLISTED ───────

    @Test
    @DisplayName("Allocation fails when application is in SUBMITTED state")
    void shouldThrowWhenApplicationNotApproved() {
        approvedApp.setStatus(HostelApplication.ApplicationStatus.SUBMITTED);

        when(applicationRepo.findById(50L)).thenReturn(Optional.of(approvedApp));

        assertThatThrownBy(() ->
                applicationService.allocateRoomAndBed(50L, 100L, 200L, "warden1"))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("APPROVED or WAITLISTED");
    }

    // ── Test 6: Duplicate active application ──────────────────

    @Test
    @DisplayName("Submission fails when student already has an active application")
    void shouldThrowOnDuplicateApplicationSubmission() {
        when(studentRepo.findByUsername("student1")).thenReturn(Optional.of(student));
        when(applicationRepo.existsByStudentAndStatusIn(eq(student), any())).thenReturn(true);

        HostelApplicationRequestDTO req = new HostelApplicationRequestDTO();
        req.setPreferredBlock("A");

        assertThatThrownBy(() -> applicationService.submitApplication("student1", req))
                .isInstanceOf(DuplicateApplicationException.class)
                .hasMessageContaining("active hostel application");
    }

    // ── Test 7: Room under maintenance rejected ───────────────

    @Test
    @DisplayName("Allocation fails when room is under maintenance")
    void shouldThrowWhenRoomUnderMaintenance() {
        room.setStatus(Room.RoomStatus.UNDER_MAINTENANCE);

        when(applicationRepo.findById(50L)).thenReturn(Optional.of(approvedApp));
        when(roomRepo.findById(100L)).thenReturn(Optional.of(room));

        assertThatThrownBy(() ->
                applicationService.allocateRoomAndBed(50L, 100L, 200L, "warden1"))
                .isInstanceOf(AllocationException.class)
                .hasMessageContaining("under maintenance");
    }

    // ── Test 8: Successful allocation ────────────────────────

    @Test
    @DisplayName("Allocation succeeds with valid application, room, and bed")
    void shouldAllocateSuccessfully() {
        when(applicationRepo.findById(50L)).thenReturn(Optional.of(approvedApp));
        when(roomRepo.findById(100L)).thenReturn(Optional.of(room));
        when(bedRepo.findById(200L)).thenReturn(Optional.of(availableBed));
        when(bedRepo.findByRoomIdAndStatus(100L, Bed.BedStatus.AVAILABLE))
                .thenReturn(List.of());  // After allocation, 0 available
        when(bedRepo.save(any())).thenReturn(availableBed);
        when(studentRepo.save(any())).thenReturn(student);
        when(roomRepo.save(any())).thenReturn(room);
        when(applicationRepo.save(any())).thenReturn(approvedApp);
        when(wardenRepo.findByUsername("warden1")).thenReturn(Optional.of(warden));
        doNothing().when(eventPublisher).publish(any(), any());

        ApplicationResponseDTO response = applicationService.allocateRoomAndBed(50L, 100L, 200L, "warden1");

        assertThat(response).isNotNull();
        verify(bedRepo).save(argThat(b -> b.getStatus() == Bed.BedStatus.OCCUPIED));
        verify(studentRepo).save(argThat(s -> s.getAllocatedBed() != null));
    }
}
