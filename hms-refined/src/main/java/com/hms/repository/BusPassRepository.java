package com.hms.repository;

import com.hms.entity.BusPass;
import com.hms.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusPassRepository extends JpaRepository<BusPass, Long> {

    List<BusPass> findByStudent(Student student);

    List<BusPass> findByStatus(BusPass.BusPassStatus status);

    List<BusPass> findByStudentOrderByCreatedAtDesc(Student student);

    boolean existsByStudentAndStatus(Student student, BusPass.BusPassStatus status);
}
