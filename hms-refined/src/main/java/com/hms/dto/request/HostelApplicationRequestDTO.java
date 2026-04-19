package com.hms.dto.request;

import lombok.Data;

@Data
public class HostelApplicationRequestDTO {
    private Long selectedRoomId;
    private String preferredBlock;
    private String preferredRoomType;
}
