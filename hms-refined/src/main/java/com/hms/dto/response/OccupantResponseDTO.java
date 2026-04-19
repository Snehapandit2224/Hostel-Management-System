package com.hms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OccupantResponseDTO – Student occupying a bed in a room.
 * Used when warden needs to view/select students to evict.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OccupantResponseDTO {
    private Long studentId;
    private Long bedId;
    private String bedLabel;
    private String studentName;
    private String username;
    private String email;
}
