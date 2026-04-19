package com.hms.service.impl;

import com.hms.dto.request.BusPassApplicationRequestDTO;
import com.hms.dto.request.BusPassReviewRequestDTO;
import com.hms.dto.response.BusPassResponseDTO;
import com.hms.entity.*;
import com.hms.exception.*;
import com.hms.observer.EventPayload;
import com.hms.observer.EventPublisher;
import com.hms.observer.HmsEvent;
import com.hms.repository.*;
import com.hms.service.BusPassService;
import com.hms.service.BusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * BusPassServiceImpl
 *
 * NEW feature (UML Fix): Student applies → Admin approves/rejects.
 * All steps are API-driven (no offline steps).
 *
 * Observer: status changes trigger notifications for student.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BusPassServiceImpl implements BusPassService {

    private final BusPassRepository busPassRepo;
    private final StudentRepository studentRepo;
    private final AdminRepository adminRepo;
    private final BusRepository busRepo;
    private final BusService busService;
    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public BusPassResponseDTO applyForBusPass(String username, BusPassApplicationRequestDTO req) {
        Student student = getStudent(username);
        Bus bus = getBus(req.getBusId());

        if (busPassRepo.existsByStudentAndStatus(student, BusPass.BusPassStatus.PENDING)) {
            throw new DuplicateApplicationException("You already have a pending bus pass application.");
        }
        if (busPassRepo.existsByStudentAndStatus(student, BusPass.BusPassStatus.APPROVED)) {
            throw new DuplicateApplicationException("You already have an active bus pass. Cancel it first.");
        }

        if (!bus.isActive()) {
            throw new BadRequestException("Selected bus is not active.");
        }
        if (bus.isFull()) {
            throw new BadRequestException("Selected bus is already full.");
        }

        BusPass pass = new BusPass();
        pass.setStudent(student);
        pass.setBus(bus);
        pass.setRouteNumber(bus.getBusRoute().getRouteCode());
        pass.setFromStop(bus.getBusRoute().getFromStop());
        pass.setToStop(bus.getBusRoute().getToStop());
        pass.setValidFrom(req.getValidFrom());
        pass.setValidTo(req.getValidTo());
        pass.setStatus(BusPass.BusPassStatus.PENDING);

        BusPass saved = busPassRepo.save(pass);

        busService.allocateSeat(bus.getId());

        eventPublisher.publish(HmsEvent.BUS_PASS_APPLIED, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(student.getId())
                .message("Bus pass application #" + saved.getId() + " submitted. Awaiting admin approval.")
                .referenceType("BUS_PASS")
                .build());

        log.info("[BusPass] Student {} applied for bus pass #{}", username, saved.getId());
        return toResponse(saved);
    }

    @Override
    public BusPassResponseDTO getById(Long id, String studentUsername) {
        BusPass pass = getPass(id);
        Student student = getStudent(studentUsername);
        
        // SECURITY FIX: Verify student owns this bus pass
        if (!pass.getStudent().getId().equals(student.getId())) {
            throw new UnauthorizedAccessException(
                    "You do not have permission to access this bus pass. "
                    + "Bus pass belongs to student: " + pass.getStudent().getUsername());
        }
        
        return toResponse(pass);
    }

    @Override
    public List<BusPassResponseDTO> getMyBusPasses(String username) {
        Student student = getStudent(username);
        return busPassRepo.findByStudentOrderByCreatedAtDesc(student)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<BusPassResponseDTO> getPassesByStatus(String status) {
        return busPassRepo.findByStatus(BusPass.BusPassStatus.valueOf(status.toUpperCase()))
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<BusPassResponseDTO> getAllPasses() {
        return busPassRepo.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BusPassResponseDTO reviewBusPass(Long id, String adminUsername, BusPassReviewRequestDTO req) {
        BusPass pass = getPass(id);
        Admin admin = adminRepo.findByUsername(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found: " + adminUsername));

        if (pass.getStatus() != BusPass.BusPassStatus.PENDING) {
            throw new InvalidStatusTransitionException(
                    "Bus pass is not in PENDING state. Current: " + pass.getStatus());
        }

        pass.setApprovedBy(admin);
        pass.setReviewedAt(LocalDateTime.now());
        pass.setRemarks(req.getRemarks());

        String decision = req.getDecision().toUpperCase();
        HmsEvent event;
        String msg;

        if ("APPROVED".equals(decision)) {
            pass.setStatus(BusPass.BusPassStatus.APPROVED);
            pass.setPassNumber("BP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            event = HmsEvent.BUS_PASS_APPROVED;
            msg = "Your bus pass #" + id + " has been APPROVED! Pass No: " + pass.getPassNumber();
        } else if ("REJECTED".equals(decision)) {
            pass.setStatus(BusPass.BusPassStatus.REJECTED);
            busService.releaseSeat(pass.getBus().getId());
            event = HmsEvent.BUS_PASS_REJECTED;
            msg = "Your bus pass application #" + id + " has been rejected. Remarks: " + req.getRemarks();
        } else {
            throw new InvalidStatusTransitionException("Unknown decision: " + decision);
        }

        BusPass saved = busPassRepo.save(pass);

        eventPublisher.publish(event, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(pass.getStudent().getId())
                .message(msg)
                .referenceType("BUS_PASS")
                .build());

        return toResponse(saved);
    }

    @Override
    @Transactional
    public BusPassResponseDTO cancelBusPass(Long id, String username) {
        BusPass pass = getPass(id);
        if (!pass.getStudent().getUsername().equals(username)) {
            throw new UnauthorizedAccessException("You can only cancel your own bus pass.");
        }
        if (pass.getStatus() == BusPass.BusPassStatus.CANCELLED) {
            throw new InvalidStatusTransitionException("Bus pass is already cancelled.");
        }
        if (pass.getStatus() == BusPass.BusPassStatus.PENDING || pass.getStatus() == BusPass.BusPassStatus.APPROVED) {
            busService.releaseSeat(pass.getBus().getId());
        }
        pass.setStatus(BusPass.BusPassStatus.CANCELLED);
        return toResponse(busPassRepo.save(pass));
    }

    // ── Mapping ──────────────────────────────────────────────

    private BusPassResponseDTO toResponse(BusPass b) {
        Student s = b.getStudent();
        return BusPassResponseDTO.builder()
                .id(b.getId())
                .studentId(s.getId())
                .studentName(s.getFullName())
                .studentUsn(s.getUsn())
            .busId(b.getBus() != null ? b.getBus().getId() : null)
            .busNumber(b.getBus() != null ? b.getBus().getBusNumber() : null)
            .routeId(b.getBus() != null && b.getBus().getBusRoute() != null ? b.getBus().getBusRoute().getId() : null)
            .routeName(b.getBus() != null && b.getBus().getBusRoute() != null ? b.getBus().getBusRoute().getRouteName() : null)
                .routeNumber(b.getRouteNumber())
                .fromStop(b.getFromStop())
                .toStop(b.getToStop())
                .validFrom(b.getValidFrom())
                .validTo(b.getValidTo())
                .status(b.getStatus().name())
                .passNumber(b.getPassNumber())
                .approvedByName(b.getApprovedBy() != null ? b.getApprovedBy().getFullName() : null)
                .reviewedAt(b.getReviewedAt())
                .remarks(b.getRemarks())
                .createdAt(b.getCreatedAt())
                .build();
    }

    private BusPass getPass(Long id) {
        return busPassRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bus pass not found: " + id));
    }

    private Student getStudent(String username) {
        return studentRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + username));
    }

    private Bus getBus(Long id) {
        if (id == null) {
            throw new BadRequestException("Bus selection is required.");
        }
        return busRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bus not found: " + id));
    }
}
