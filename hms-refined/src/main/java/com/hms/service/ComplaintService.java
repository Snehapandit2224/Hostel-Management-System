package com.hms.service;

import com.hms.dto.request.AssignTaskRequestDTO;
import com.hms.dto.request.ComplaintRequestDTO;
import com.hms.dto.request.ValidateComplaintRequestDTO;
import com.hms.dto.response.ComplaintResponseDTO;
import java.util.List;

public interface ComplaintService {
    ComplaintResponseDTO raiseComplaint(String username, ComplaintRequestDTO request);
    /**
     * SECURITY FIX: Get complaint by ID with ownership verification.
     * @param id Complaint ID
     * @param studentUsername Current student username for ownership check
     * @return ComplaintResponseDTO if student owns this complaint
     * @throws UnauthorizedAccessException if student does not own this complaint
     */
    ComplaintResponseDTO getComplaintById(Long id, String studentUsername);
    List<ComplaintResponseDTO> getMyComplaints(String username);
    List<ComplaintResponseDTO> getComplaintsByStatus(String status);
    List<ComplaintResponseDTO> getAllComplaints();
    ComplaintResponseDTO validateComplaint(Long id, String wardenUsername, ValidateComplaintRequestDTO req);
    ComplaintResponseDTO assignToStaff(Long complaintId, String wardenUsername, AssignTaskRequestDTO req);
}
