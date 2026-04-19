package com.hms.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
@Data
public class BusPassApplicationRequestDTO {
    @NotNull public Long busId;
    public String routeNumber;
    public String fromStop;
    public String toStop;
    @NotNull  public LocalDate validFrom;
    @NotNull  public LocalDate validTo;
}
