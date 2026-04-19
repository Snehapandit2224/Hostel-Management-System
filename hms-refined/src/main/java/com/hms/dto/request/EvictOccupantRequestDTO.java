package com.hms.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * EvictOccupantRequestDTO – Request to evict a student from a bed.
 * Warden provides: which bed to vacate, and new room status after eviction.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvictOccupantRequestDTO {
    private Long bedId;                    // The bed from which to evict
    private String reason;                 // Why the student is being evicted
    private String newRoomStatus;          // The status to set after eviction (e.g., "AVAILABLE", "PARTIALLY_OCCUPIED")
}
