package com.hms.service;

import com.hms.dto.request.ApplicationReviewRequestDTO;
import com.hms.dto.request.HostelApplicationRequestDTO;
import com.hms.dto.response.ApplicationResponseDTO;
import java.util.List;

public interface ApplicationService {
    ApplicationResponseDTO submitApplication(String username, HostelApplicationRequestDTO request);
    /**
     * SECURITY FIX: Get application by ID with ownership verification.
     * @param id Application ID
     * @param studentUsername Current student username for ownership check
     * @return ApplicationResponseDTO if student owns this application
     * @throws UnauthorizedAccessException if student does not own this application
     */
    ApplicationResponseDTO getApplicationById(Long id, String studentUsername);
    List<ApplicationResponseDTO> getMyApplications(String username);
    List<ApplicationResponseDTO> getApplicationsByStatus(String status);
    List<ApplicationResponseDTO> getAllApplications();
    ApplicationResponseDTO reviewApplication(Long id, String wardenUsername, ApplicationReviewRequestDTO req);
    ApplicationResponseDTO allocateRoomAndBed(Long applicationId, Long roomId, Long bedId, String wardenUsername);
}
