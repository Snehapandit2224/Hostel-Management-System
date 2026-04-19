package com.hms.repository;

import com.hms.entity.FeePayment;
import com.hms.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {

    List<FeePayment> findByStudent(Student student);

    List<FeePayment> findByStudentOrderByCreatedAtDesc(Student student);

    List<FeePayment> findByStatus(FeePayment.PaymentStatus status);

    List<FeePayment> findByStudentAndStatus(Student student, FeePayment.PaymentStatus status);

    /**
     * Sum of all successful payments. Uses string comparison for enum values.
     * Handles null if no successful payments exist.
     */
    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FeePayment f " +
           "WHERE f.status = 'SUCCESS' OR f.status = 'VERIFIED'")
    BigDecimal sumSuccessfulPayments();
}
