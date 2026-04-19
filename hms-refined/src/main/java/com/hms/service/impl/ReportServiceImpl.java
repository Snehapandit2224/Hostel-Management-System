package com.hms.service.impl;

import com.hms.entity.*;
import com.hms.repository.*;
import com.hms.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ReportServiceImpl – generates summary data maps consumed by controllers.
 * SRP: Only aggregation / reporting logic. No business mutations.
 */
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final RoomRepository roomRepo;
    private final BedRepository bedRepo;
    private final FeePaymentRepository feeRepo;
    private final ComplaintRepository complaintRepo;
    private final MaintenanceTaskRepository taskRepo;

    @Override
    public Map<String, Object> generateOccupancyReport(String username) {
        Map<String, Object> report = new LinkedHashMap<>();
        long totalRooms   = roomRepo.count();
        long totalBeds    = bedRepo.count();
        long occupiedBeds = bedRepo.findAll().stream()
                .filter(b -> b.getStatus() == Bed.BedStatus.OCCUPIED).count();
        long availBeds    = totalBeds - occupiedBeds;

        report.put("totalRooms", totalRooms);
        report.put("totalBeds",  totalBeds);
        report.put("occupiedBeds", occupiedBeds);
        report.put("availableBeds", availBeds);
        report.put("occupancyPercent", totalBeds > 0
                ? String.format("%.1f%%", (occupiedBeds * 100.0 / totalBeds)) : "0%");

        // Per-block breakdown
        Map<String, Long> byBlock = roomRepo.findAll().stream()
                .collect(Collectors.groupingBy(Room::getBlock, Collectors.counting()));
        report.put("roomsByBlock", byBlock);

        return report;
    }

    @Override
    public Map<String, Object> generateFeeReport(String username, String period) {
        Map<String, Object> report = new LinkedHashMap<>();
        var all = feeRepo.findAll();
        var latestByObligation = latestPaymentsByObligation(all);

        long total   = latestByObligation.size();
        long success = latestByObligation.stream().filter(f -> f.getStatus() == FeePayment.PaymentStatus.SUCCESS
                || f.getStatus() == FeePayment.PaymentStatus.VERIFIED).count();
        long pending = latestByObligation.stream().filter(f -> f.getStatus() == FeePayment.PaymentStatus.PENDING
                || f.getStatus() == FeePayment.PaymentStatus.PROCESSING
                || f.getStatus() == FeePayment.PaymentStatus.OVERDUE).count();
        long failed  = latestByObligation.stream().filter(f -> f.getStatus() == FeePayment.PaymentStatus.FAILED).count();
        BigDecimal totalPendingAmount = calculateOutstandingCompulsoryDues(all);
        BigDecimal totalCollected = latestByObligation.stream()
                .filter(f -> f.getStatus() == FeePayment.PaymentStatus.SUCCESS
                        || f.getStatus() == FeePayment.PaymentStatus.VERIFIED)
                .map(FeePayment::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        report.put("totalPayments", total);
        report.put("successfulPayments", success);
        report.put("pendingPayments", pending);
        report.put("failedPayments", failed);
        report.put("totalCollected", totalCollected);
        report.put("totalPendingAmount", totalPendingAmount);
        report.put("period", period);

        Map<String, Long> byMethod = latestByObligation.stream()
                .filter(f -> f.getPaymentMethod() != null)
                .collect(Collectors.groupingBy(FeePayment::getPaymentMethod, Collectors.counting()));
        report.put("paymentsByMethod", byMethod);

        return report;
    }

        /**
         * Computes unpaid compulsory dues across all students without counting retries
         * as multiple dues for the same obligation.
         */
        private BigDecimal calculateOutstandingCompulsoryDues(List<FeePayment> payments) {
                Map<String, List<FeePayment>> obligations = payments.stream()
                                .filter(f -> f.getCategory() == FeePayment.FeeCategory.COMPULSORY)
                                .collect(Collectors.groupingBy(f ->
                                                f.getStudent().getId() + "|" + f.getFeeType() + "|" + (f.getSemester() == null ? "NA" : f.getSemester())));

                BigDecimal dues = BigDecimal.ZERO;
                for (List<FeePayment> entries : obligations.values()) {
                        boolean paid = entries.stream().anyMatch(f ->
                                        f.getStatus() == FeePayment.PaymentStatus.SUCCESS
                                                        || f.getStatus() == FeePayment.PaymentStatus.VERIFIED);
                        if (!paid) {
                                BigDecimal amount = entries.stream()
                                                .max(Comparator.comparing(FeePayment::getCreatedAt))
                                                .map(FeePayment::getAmount)
                                                .orElse(BigDecimal.ZERO);
                                dues = dues.add(amount);
                        }
                }

                return dues;
        }

        private List<FeePayment> latestPaymentsByObligation(List<FeePayment> payments) {
                return payments.stream()
                                .collect(Collectors.groupingBy(f ->
                                                f.getStudent().getId() + "|" + f.getFeeType() + "|"
                                                                + (f.getSemester() == null ? "NA" : f.getSemester())
                                                                + "|" + f.getCategory()))
                                .values().stream()
                                .map(entries -> entries.stream()
                                                .max(Comparator.comparing(FeePayment::getCreatedAt))
                                                .orElse(null))
                                .filter(Objects::nonNull)
                                .toList();
        }

    @Override
    public Map<String, Object> generateComplaintReport(String username) {
        Map<String, Object> report = new LinkedHashMap<>();
        var all = complaintRepo.findAll();

        report.put("total", all.size());
        Map<String, Long> byStatus = all.stream()
                .collect(Collectors.groupingBy(c -> c.getStatus().name(), Collectors.counting()));
        report.put("byStatus", byStatus);

        Map<String, Long> byCategory = all.stream()
                .collect(Collectors.groupingBy(c -> c.getCategory().name(), Collectors.counting()));
        report.put("byCategory", byCategory);

        Map<String, Long> byPriority = all.stream()
                .collect(Collectors.groupingBy(c -> c.getPriority().name(), Collectors.counting()));
        report.put("byPriority", byPriority);

        return report;
    }

    @Override
    public Map<String, Object> generateMaintenanceReport(String username) {
        Map<String, Object> report = new LinkedHashMap<>();
        var all = taskRepo.findAll();

        report.put("total", all.size());
        long completed = all.stream()
                .filter(t -> t.getStatus() == MaintenanceTask.TaskStatus.COMPLETED).count();
        long inProgress = all.stream()
                .filter(t -> t.getStatus() == MaintenanceTask.TaskStatus.IN_PROGRESS).count();
        long pending = all.stream()
                .filter(t -> t.getStatus() == MaintenanceTask.TaskStatus.CREATED
                        || t.getStatus() == MaintenanceTask.TaskStatus.NOTIFIED
                        || t.getStatus() == MaintenanceTask.TaskStatus.ACKNOWLEDGED).count();

        report.put("completed", completed);
        report.put("inProgress", inProgress);
        report.put("pending", pending);

        Map<String, Long> byStaff = all.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getAssignedTo().getFullName(), Collectors.counting()));
        report.put("tasksByStaff", byStaff);

        return report;
    }
}
