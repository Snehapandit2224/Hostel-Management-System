package com.hms.service;

import com.hms.dto.request.BusPassApplicationRequestDTO;
import com.hms.dto.request.BusPassReviewRequestDTO;
import com.hms.dto.response.BusPassResponseDTO;
import java.util.List;

public interface BusPassService {
    BusPassResponseDTO applyForBusPass(String username, BusPassApplicationRequestDTO request);
    /**
     * SECURITY FIX: Get bus pass by ID with ownership verification.
     * @param id Bus pass ID
     * @param studentUsername Current student username for ownership check
     * @return BusPassResponseDTO if student owns this bus pass
     * @throws UnauthorizedAccessException if student does not own this bus pass
     */
    BusPassResponseDTO getById(Long id, String studentUsername);
    List<BusPassResponseDTO> getMyBusPasses(String username);
    List<BusPassResponseDTO> getPassesByStatus(String status);
    List<BusPassResponseDTO> getAllPasses();
    BusPassResponseDTO reviewBusPass(Long id, String adminUsername, BusPassReviewRequestDTO req);
    BusPassResponseDTO cancelBusPass(Long id, String username);
}
