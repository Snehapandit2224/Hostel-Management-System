package com.hms.service.impl;

import com.hms.dto.response.MaintenanceStaffResponseDTO;
import com.hms.entity.MaintenanceStaff;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.MaintenanceStaffRepository;
import com.hms.service.MaintenanceStaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaintenanceStaffServiceImpl implements MaintenanceStaffService {

    private final MaintenanceStaffRepository staffRepository;

    @Override
    public List<MaintenanceStaffResponseDTO> getAllStaff() {
        return staffRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public List<MaintenanceStaffResponseDTO> getAvailableStaff() {
        // Return all staff (in future: could filter by availability/task count)
        return getAllStaff();
    }

    @Override
    public MaintenanceStaffResponseDTO getStaffById(Long id) {
        MaintenanceStaff staff = staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + id));
        return toDTO(staff);
    }

    private MaintenanceStaffResponseDTO toDTO(MaintenanceStaff staff) {
        return MaintenanceStaffResponseDTO.builder()
                .id(staff.getId())
                .fullName(staff.getFullName())
                .employeeId(staff.getEmployeeId())
                .specialization(staff.getSpecialization())
                .phoneNumber(staff.getPhoneNumber())
                .build();
    }
}
