package com.hms.service.impl;

import com.hms.dto.request.ApplicationReviewRequestDTO;
import com.hms.dto.request.HostelApplicationRequestDTO;
import com.hms.dto.response.ApplicationResponseDTO;
import com.hms.entity.*;
import com.hms.exception.*;
import com.hms.observer.EventPayload;
import com.hms.observer.EventPublisher;
import com.hms.observer.HmsEvent;
import com.hms.repository.*;
import com.hms.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ApplicationServiceImpl
 *
 * Covers the full Hostel Application and Room Allocation flow:
 *   Student submits → Warden reviews → Room+Bed allocated → Fee generated
 *
 * GRASP Controller: mediates between the Student actor and the
 *   allocation subsystem (RoomRepository, BedRepository).
 *
 * Observer Pattern: fires events so NotificationObserver sends alerts automatically.
 * SRP: Only application lifecycle and allocation logic lives here.
 *
 * SINGLETON: Spring manages one instance of this service bean.
 *
 * ALLOCATION RULES ENFORCED (service layer is the single source of truth):
 *   1. Room must not be under maintenance
 *   2. Room must have at least one available bed
 *   3. The specific bed must belong to the selected room
 *   4. The bed must be in AVAILABLE status
 *   5. The student must not already have an active bed allocation
 *
 * DB-LEVEL SAFETY: Bed has @Version for optimistic locking so concurrent
 *   allocation attempts fail cleanly rather than double-allocating.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationServiceImpl implements ApplicationService {

    private static final BigDecimal SINGLE_ROOM_FEE = new BigDecimal("60000.00");
    private static final BigDecimal DOUBLE_ROOM_FEE = new BigDecimal("50000.00");
    private static final BigDecimal TRIPLE_ROOM_FEE = new BigDecimal("40000.00");

    private final HostelApplicationRepository applicationRepo;
    private final StudentRepository studentRepo;
    private final WardenRepository wardenRepo;
    private final RoomRepository roomRepo;
    private final BedRepository bedRepo;
    private final FeePaymentRepository feePaymentRepo;
    private final EventPublisher eventPublisher;

    // ── Student actions ──────────────────────────────────────

    @Override
    @Transactional
    public ApplicationResponseDTO submitApplication(String username, HostelApplicationRequestDTO req) {
        Student student = getStudent(username);

        // Guard: prevent duplicate active applications
        List<HostelApplication.ApplicationStatus> activeStatuses = List.of(
                HostelApplication.ApplicationStatus.DRAFT,
                HostelApplication.ApplicationStatus.SUBMITTED,
                HostelApplication.ApplicationStatus.UNDER_REVIEW,
                HostelApplication.ApplicationStatus.APPROVED,
                HostelApplication.ApplicationStatus.WAITLISTED,
                HostelApplication.ApplicationStatus.ROOM_ALLOCATED
        );
        if (applicationRepo.existsByStudentAndStatusIn(student, activeStatuses)) {
            throw new DuplicateApplicationException(
                    "You already have an active hostel application. Cancel it before applying again.");
        }

        if (req.getSelectedRoomId() == null) {
            throw new BadRequestException("Please select a room before submitting your application.");
        }

        Room selectedRoom = roomRepo.findById(req.getSelectedRoomId())
            .orElseThrow(() -> new ResourceNotFoundException("Selected room not found: " + req.getSelectedRoomId()));

        if (selectedRoom.getStatus() == Room.RoomStatus.UNDER_MAINTENANCE || !selectedRoom.hasAvailableBed()) {
            throw new BadRequestException("Selected room is not currently available for allocation.");
        }

        HostelApplication app = new HostelApplication();
        app.setStudent(student);
        app.setSelectedRoom(selectedRoom);

        // Keep preferred fields for compatibility, deriving from selected room when absent.
        app.setPreferredBlock(req.getPreferredBlock() != null && !req.getPreferredBlock().isBlank()
            ? req.getPreferredBlock()
            : selectedRoom.getBlock());
        app.setPreferredRoomType(req.getPreferredRoomType() != null && !req.getPreferredRoomType().isBlank()
            ? req.getPreferredRoomType()
            : selectedRoom.getRoomType().name());
        app.setStatus(HostelApplication.ApplicationStatus.SUBMITTED);

        HostelApplication saved = applicationRepo.save(app);

        ensureAccommodationFeeForSelection(student, selectedRoom);

        // Observer: notify student that application was received
        eventPublisher.publish(HmsEvent.APPLICATION_SUBMITTED, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(student.getId())
                .message("Your hostel application #" + saved.getId() + " has been submitted successfully.")
                .referenceType("APPLICATION")
                .build());

        log.info("[Application] Student {} submitted application #{}", username, saved.getId());
        return toResponse(saved);
    }

    @Override
    public ApplicationResponseDTO getApplicationById(Long id, String studentUsername) {
        HostelApplication app = getApp(id);
        Student student = getStudent(studentUsername);
        
        // SECURITY FIX: Verify student owns this application
        if (!app.getStudent().getId().equals(student.getId())) {
            throw new UnauthorizedAccessException(
                    "You do not have permission to access this application. "
                    + "Application belongs to student: " + app.getStudent().getUsername());
        }
        
        return toResponse(app);
    }

    @Override
    public List<ApplicationResponseDTO> getMyApplications(String username) {
        Student student = getStudent(username);
        return applicationRepo.findByStudentOrderByCreatedAtDesc(student).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<ApplicationResponseDTO> getApplicationsByStatus(String status) {
        HostelApplication.ApplicationStatus s;
        try {
            s = HostelApplication.ApplicationStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unknown application status: " + status);
        }
        return applicationRepo.findByStatus(s).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<ApplicationResponseDTO> getAllApplications() {
        return applicationRepo.findAll().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    // ── Warden actions ───────────────────────────────────────

    @Override
    @Transactional
    public ApplicationResponseDTO reviewApplication(Long id, String wardenUsername,
                                                 ApplicationReviewRequestDTO req) {
        HostelApplication app = getApp(id);
        Warden warden = getWarden(wardenUsername);

        if (app.getStatus() != HostelApplication.ApplicationStatus.SUBMITTED
                && app.getStatus() != HostelApplication.ApplicationStatus.UNDER_REVIEW) {
            throw new InvalidStatusTransitionException(
                    "Application is in '" + app.getStatus() + "' state and cannot be reviewed now.");
        }

        app.setReviewedBy(warden);
        app.setReviewedAt(LocalDateTime.now());   // AUDIT: track when review happened
        app.setStatus(HostelApplication.ApplicationStatus.UNDER_REVIEW);

        String decision = req.getDecision().toUpperCase();
        HmsEvent event;
        String notifMsg;

        switch (decision) {
            case "APPROVED" -> {
                app.setStatus(HostelApplication.ApplicationStatus.APPROVED);
                app.setRemarks(req.getRemarks());
                event = HmsEvent.APPLICATION_APPROVED;
                notifMsg = "Your hostel application #" + id + " has been APPROVED! Room will be allocated shortly.";

                // If room+bed hints provided, allocate immediately
                if (req.getRoomId() != null && req.getBedId() != null) {
                    applicationRepo.save(app);
                    return allocateRoomAndBed(id, req.getRoomId(), req.getBedId(), wardenUsername);
                }
            }
            case "REJECTED" -> {
                app.setStatus(HostelApplication.ApplicationStatus.REJECTED);
                app.setRejectionReason(req.getRejectionReason());
                event = HmsEvent.APPLICATION_REJECTED;
                notifMsg = "Your hostel application #" + id + " was rejected. Reason: " + req.getRejectionReason();
            }
            case "WAITLISTED" -> {
                app.setStatus(HostelApplication.ApplicationStatus.WAITLISTED);
                app.setRemarks(req.getRemarks());
                event = HmsEvent.APPLICATION_WAITLISTED;
                notifMsg = "Your hostel application #" + id + " has been waitlisted due to limited availability.";
            }
            default -> throw new InvalidStatusTransitionException("Unknown decision: " + decision +
                    ". Valid values: APPROVED, REJECTED, WAITLISTED");
        }

        HostelApplication saved = applicationRepo.save(app);

        eventPublisher.publish(event, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(app.getStudent().getId())
                .message(notifMsg)
                .referenceType("APPLICATION")
                .build());

        return toResponse(saved);
    }

    /**
     * ROOM + BED ALLOCATION — Strict rule enforcement.
     *
     * This method is the single allocation point. All constraints are checked
     * here in the service layer. Controllers only delegate — no allocation
     * logic leaks into controllers.
     *
     * Rules:
     *   1. Application must be APPROVED or WAITLISTED before allocation
     *   2. Student must not already have a bed allocated
     *   3. Room must not be under maintenance
     *   4. Room must have available capacity (hasAvailableBed())
     *   5. Bed must belong to the selected room (prevents cross-room assignment)
     *   6. Bed must be in AVAILABLE status (prevents double-allocation)
     *
     * @Transactional ensures atomicity: bed status + student allocation + room status
     * all update together, or none do. Combined with @Version on Bed, this prevents
     * race conditions where two concurrent requests grab the same bed.
     */
    @Override
    @Transactional
    public ApplicationResponseDTO allocateRoomAndBed(Long applicationId, Long roomId,
                                                   Long bedId, String wardenUsername) {
        HostelApplication app = getApp(applicationId);
        final Long requestedRoomId = roomId;

        // Rule 1: Application must be in an allocatable state
        if (app.getStatus() != HostelApplication.ApplicationStatus.APPROVED
                && app.getStatus() != HostelApplication.ApplicationStatus.WAITLISTED) {
            throw new InvalidStatusTransitionException(
                    "Application must be APPROVED or WAITLISTED before room allocation. Current: "
                            + app.getStatus());
        }

        Student student = app.getStudent();

        // Hard gate: accommodation payment must be explicitly VERIFIED by warden.
        ensureAccommodationFeeVerified(student);

        // Gate allocation only when grouped compulsory dues are fully cleared and verified.
        BigDecimal outstandingDues = calculateDues(student);
        if (outstandingDues.compareTo(BigDecimal.ZERO) > 0) {
            throw new AllocationException(
            "Cannot allocate room. Student has unpaid or unverified compulsory dues of ₹" + outstandingDues);
        }

        // Rule 2: Student must not already have a bed
        if (student.getAllocatedBed() != null) {
            throw new AllocationException(
                    "Student already has a bed allocated: " + student.getAllocatedBed().getBedLabel()
                    + " in room " + student.getAllocatedBed().getRoom().getRoomNumber());
        }

        Room room;
        if (requestedRoomId != null) {
            room = roomRepo.findById(requestedRoomId)
                    .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + requestedRoomId));
            if (app.getSelectedRoom() != null && !app.getSelectedRoom().getId().equals(requestedRoomId)) {
                throw new AllocationException("Room mismatch. Student selected room "
                        + app.getSelectedRoom().getRoomNumber() + ".");
            }
        } else if (app.getSelectedRoom() != null) {
            room = app.getSelectedRoom();
        } else {
            throw new AllocationException("No selected room found for this application.");
        }
        final Long effectiveRoomId = room.getId();

        // Rule 3: Room must not be under maintenance
        if (room.getStatus() == Room.RoomStatus.UNDER_MAINTENANCE) {
            throw new AllocationException("Room " + room.getRoomNumber() + " is under maintenance and cannot accept allocations.");
        }

        // Rule 4: Room must have capacity
        if (!room.hasAvailableBed()) {
            throw new AllocationException("Room " + room.getRoomNumber() + " has no available beds (capacity: "
                    + room.getCapacity() + ").");
        }

        Bed bed = bedRepo.findById(bedId)
                .orElseThrow(() -> new ResourceNotFoundException("Bed not found: " + bedId));

        // Rule 5: Bed must belong to the selected room
        if (!bed.getRoom().getId().equals(effectiveRoomId)) {
            throw new AllocationException("Bed " + bed.getBedLabel()
                    + " does not belong to room " + room.getRoomNumber()
                    + ". It belongs to room " + bed.getRoom().getRoomNumber() + ".");
        }

        // Rule 6: Bed must be AVAILABLE
        if (bed.getStatus() != Bed.BedStatus.AVAILABLE) {
            throw new AllocationException("Bed " + bed.getBedLabel()
                    + " is not available. Current status: " + bed.getStatus());
        }

        // ── Perform allocation atomically ───────────────────────
        bed.setStatus(Bed.BedStatus.OCCUPIED);
        bedRepo.save(bed);   // @Version check happens here — fails fast on concurrent allocation

        student.setAllocatedBed(bed);
        studentRepo.save(student);

        // Recompute room status from actual bed data (single source of truth)
        long availableAfter = bedRepo.findByRoomIdAndStatus(effectiveRoomId, Bed.BedStatus.AVAILABLE).size();
        room.setStatus(availableAfter == 0 ? Room.RoomStatus.FULL : Room.RoomStatus.PARTIALLY_OCCUPIED);
        roomRepo.save(room);

        app.setAllocatedRoom(room);
        app.setAllocatedBed(bed);
        app.setStatus(HostelApplication.ApplicationStatus.ROOM_ALLOCATED);
        HostelApplication saved = applicationRepo.save(app);

        // Observer: notify student and warden
        Warden warden = getWarden(wardenUsername);
        String msg = "Room " + room.getRoomNumber() + ", Bed " + bed.getBedLabel()
                + " allocated successfully. Welcome to the hostel!";

        eventPublisher.publish(HmsEvent.BED_ALLOCATED, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(student.getId())
                .secondaryRecipientId(warden.getId())
                .message(msg)
                .referenceType("APPLICATION")
                .build());

        log.info("[Allocation] Student {} → Room {} / Bed {}",
                student.getUsn(), room.getRoomNumber(), bed.getBedLabel());
        return toResponse(saved);
    }

    // ── Fee Validation Helpers ───────────────────────────────

    /**
     * Calculate outstanding compulsory dues for a student.
     *
     * Important: each compulsory fee obligation (feeType + semester) is counted once.
     * This avoids inflating dues when a student retries the same payment and multiple
     * fee payment rows exist for the same obligation.
     */
    public BigDecimal calculateDues(Student student) {
        List<FeePayment> allFees = feePaymentRepo.findByStudent(student);

        Map<String, List<FeePayment>> obligations = allFees.stream()
                .filter(f -> f.getCategory() == FeePayment.FeeCategory.COMPULSORY)
                .collect(Collectors.groupingBy(f -> f.getFeeType() + "|" + (f.getSemester() == null ? "NA" : f.getSemester())));

        BigDecimal totalDue = BigDecimal.ZERO;
        for (List<FeePayment> entries : obligations.values()) {
                // Strict policy: compulsory dues are considered settled only after warden verification.
                boolean paid = entries.stream().anyMatch(f ->
                    f.getStatus() == FeePayment.PaymentStatus.VERIFIED);

            if (!paid) {
                BigDecimal amountForObligation = entries.stream()
                        .max(Comparator.comparing(FeePayment::getCreatedAt))
                        .map(FeePayment::getAmount)
                        .orElse(BigDecimal.ZERO);
                totalDue = totalDue.add(amountForObligation);
            }
        }

        return totalDue;
    }

    /**
     * Check if all compulsory fees are paid.
     * Returns true only if all compulsory fees are VERIFIED.
     */
    public boolean areAllCompulsoryFeesPaid(Student student) {
        return calculateDues(student).compareTo(BigDecimal.ZERO) == 0;
    }

    // ── Mapping ──────────────────────────────────────────────

    private ApplicationResponseDTO toResponse(HostelApplication a) {
        Student s = a.getStudent();
        Room selected = a.getSelectedRoom();
        Room r    = a.getAllocatedRoom();
        Bed  b    = a.getAllocatedBed();
        return ApplicationResponseDTO.builder()
                .id(a.getId())
                .studentId(s.getId())
                .studentName(s.getFullName())
                .studentUsn(s.getUsn())
                .status(a.getStatus().name())
                .preferredBlock(a.getPreferredBlock())
                .preferredRoomType(a.getPreferredRoomType())
                .selectedRoomId(selected != null ? selected.getId() : null)
                .selectedRoomNumber(selected != null ? selected.getRoomNumber() : null)
                .selectedRoomType(selected != null ? selected.getRoomType().name() : null)
                .selectedRoomAllocationFee(selected != null ? getAccommodationFeeForRoom(selected) : null)
                .allocatedRoomId(r != null ? r.getId() : null)
                .allocatedRoomNumber(r != null ? r.getRoomNumber() : null)
                .allocatedRoomType(r != null ? r.getRoomType().name() : null)
                .allocatedBedId(b != null ? b.getId() : null)
                .allocatedBedLabel(b != null ? b.getBedLabel() : null)
                .reviewedByName(a.getReviewedBy() != null ? a.getReviewedBy().getFullName() : null)
                .reviewedAt(a.getReviewedAt())
                .rejectionReason(a.getRejectionReason())
                .remarks(a.getRemarks())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .dues(calculateDues(s))  // Calculate outstanding fees
                .build();
    }

    private HostelApplication getApp(Long id) {
        return applicationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
    }

    private Student getStudent(String username) {
        return studentRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + username));
    }

    private Warden getWarden(String username) {
        return wardenRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Warden not found: " + username));
    }

    private BigDecimal getAccommodationFeeForRoom(Room room) {
        if (room.getRoomType() == null) {
            return TRIPLE_ROOM_FEE;
        }
        return switch (room.getRoomType()) {
            case SINGLE -> SINGLE_ROOM_FEE;
            case DOUBLE -> DOUBLE_ROOM_FEE;
            case TRIPLE -> TRIPLE_ROOM_FEE;
        };
    }

    private void ensureAccommodationFeeVerified(Student student) {
        String semester = "SEM_" + student.getSemester();
        List<FeePayment> accommodationFees = feePaymentRepo.findByStudent(student).stream()
                .filter(f -> FeePayment.FeeType.ACCOMMODATION.name().equalsIgnoreCase(f.getFeeType()))
                .filter(f -> semester.equals(f.getSemester()))
                .toList();

        if (accommodationFees.isEmpty()) {
            throw new AllocationException(
                    "Cannot allocate bed. Accommodation fee is not initiated for " + semester + ".");
        }

        boolean verified = accommodationFees.stream()
                .anyMatch(f -> f.getStatus() == FeePayment.PaymentStatus.VERIFIED);
        if (!verified) {
            throw new AllocationException(
                    "Cannot allocate bed. Accommodation fee must be verified by warden before allocation.");
        }
    }

    private void ensureAccommodationFeeForSelection(Student student, Room selectedRoom) {
        String semester = "SEM_" + student.getSemester();
        BigDecimal amount = getAccommodationFeeForRoom(selectedRoom);

        List<FeePayment> existing = feePaymentRepo.findByStudent(student).stream()
                .filter(f -> FeePayment.FeeType.ACCOMMODATION.name().equals(f.getFeeType()))
                .filter(f -> semester.equals(f.getSemester()))
                .toList();

        boolean alreadyPaid = existing.stream().anyMatch(f ->
                f.getStatus() == FeePayment.PaymentStatus.SUCCESS
                        || f.getStatus() == FeePayment.PaymentStatus.VERIFIED);
        if (alreadyPaid) {
            return;
        }

        FeePayment target = existing.stream()
                .filter(f -> EnumSet.of(
                        FeePayment.PaymentStatus.PENDING,
                        FeePayment.PaymentStatus.FAILED,
                        FeePayment.PaymentStatus.OVERDUE
                ).contains(f.getStatus()))
                .max(Comparator.comparing(FeePayment::getCreatedAt))
                .orElse(null);

        if (target == null) {
            FeePayment newFee = new FeePayment();
            newFee.setStudent(student);
            newFee.setFeeType(FeePayment.FeeType.ACCOMMODATION.name());
            newFee.setCategory(FeePayment.FeeCategory.COMPULSORY);
            newFee.setSemester(semester);
            newFee.setAmount(amount);
            newFee.setStatus(FeePayment.PaymentStatus.PENDING);
            newFee.setDueDate(LocalDate.now().plusDays(7));
            feePaymentRepo.save(newFee);
            return;
        }

        target.setAmount(amount);
        target.setDueDate(LocalDate.now().plusDays(7));
        feePaymentRepo.save(target);
    }
}
