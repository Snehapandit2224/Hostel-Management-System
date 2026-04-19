package com.hms.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class CreateRoomRequestDTO {
    @NotBlank public String roomNumber;
    @NotBlank public String block;
    @NotNull  public Integer floor;
    @NotNull  public Integer capacity;
    @NotBlank public String roomType; // SINGLE | DOUBLE | TRIPLE
}
