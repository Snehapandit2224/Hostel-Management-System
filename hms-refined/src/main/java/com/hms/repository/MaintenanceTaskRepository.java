package com.hms.repository;

import com.hms.entity.MaintenanceStaff;
import com.hms.entity.MaintenanceTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceTaskRepository extends JpaRepository<MaintenanceTask, Long> {

    List<MaintenanceTask> findByAssignedTo(MaintenanceStaff staff);

    List<MaintenanceTask> findByStatus(MaintenanceTask.TaskStatus status);

    List<MaintenanceTask> findByAssignedToAndStatus(MaintenanceStaff staff, MaintenanceTask.TaskStatus status);

    Optional<MaintenanceTask> findByComplaintId(Long complaintId);
}
