package com.hms.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
@Data
public class BusPassApplicationRequestDTO {
    @NotBlank public String routeNumber;
    @NotBlank public String fromStop;
    @NotBlank public String toStop;
    @NotNull  public LocalDate validFrom;
    @NotNull  public LocalDate validTo;
}
