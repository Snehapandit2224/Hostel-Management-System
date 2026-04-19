package com.hms.repository;

import com.hms.entity.Complaint;
import com.hms.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByStudent(Student student);

    List<Complaint> findByStatus(Complaint.ComplaintStatus status);

    List<Complaint> findByCategory(Complaint.ComplaintCategory category);

    List<Complaint> findByStatusOrderByPriorityDescCreatedAtAsc(Complaint.ComplaintStatus status);

    List<Complaint> findByStudentOrderByCreatedAtDesc(Student student);
}
