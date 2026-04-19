package com.hms.service;

import com.hms.dto.response.MaintenanceStaffResponseDTO;
import java.util.List;

public interface MaintenanceStaffService {
    List<MaintenanceStaffResponseDTO> getAllStaff();
    List<MaintenanceStaffResponseDTO> getAvailableStaff();
    MaintenanceStaffResponseDTO getStaffById(Long id);
}
