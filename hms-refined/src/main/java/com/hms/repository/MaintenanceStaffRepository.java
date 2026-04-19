package com.hms.repository;

import com.hms.entity.MaintenanceStaff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceStaffRepository extends JpaRepository<MaintenanceStaff, Long> {
    Optional<MaintenanceStaff> findByUsername(String username);
    List<MaintenanceStaff> findBySpecialization(String specialization);
}
