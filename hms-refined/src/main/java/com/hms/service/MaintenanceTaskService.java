package com.hms.service;

import com.hms.dto.request.UpdateTaskStatusRequestDTO;
import com.hms.dto.response.MaintenanceTaskResponseDTO;
import java.util.List;

public interface MaintenanceTaskService {
    MaintenanceTaskResponseDTO getTaskById(Long id);
    /**
     * SECURITY FIX: Get task by ID with ownership/authorization check.
     * Maintenance staff can only see their own assigned tasks.
     * @param id Task ID
     * @param staffUsername Current maintenance staff username
     * @return MaintenanceTaskResponseDTO if staff is assigned to this task
     * @throws UnauthorizedAccessException if staff is not assigned to this task
     */
    MaintenanceTaskResponseDTO getTaskByIdForStaff(Long id, String staffUsername);
    List<MaintenanceTaskResponseDTO> getMyTasks(String username);
    List<MaintenanceTaskResponseDTO> getTasksByStatus(String status);
    List<MaintenanceTaskResponseDTO> getAllTasks();
    MaintenanceTaskResponseDTO updateTaskStatus(Long id, String staffUsername, UpdateTaskStatusRequestDTO req);
}
