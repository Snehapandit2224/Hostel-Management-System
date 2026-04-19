package com.hms.repository;

import com.hms.entity.HostelApplication;
import com.hms.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HostelApplicationRepository extends JpaRepository<HostelApplication, Long> {

    List<HostelApplication> findByStudent(Student student);

    List<HostelApplication> findByStudentOrderByCreatedAtDesc(Student student);

    List<HostelApplication> findByStatus(HostelApplication.ApplicationStatus status);

    Optional<HostelApplication> findByStudentAndStatusIn(
            Student student, List<HostelApplication.ApplicationStatus> statuses);

    boolean existsByStudentAndStatusIn(
            Student student, List<HostelApplication.ApplicationStatus> statuses);
}
