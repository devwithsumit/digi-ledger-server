package com.shery.digiledger.dto.occupancy;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OccupancyCreationDto {
    @NotNull
    private Long roomId;

    @NotNull
    @Size(min = 1)
    private String tenantName;

    private String phone;

    @Min(1)
    private Integer peopleCount;

    @NotNull
    private BigDecimal rentAmount;

    @NotNull
    private LocalDate startDate = LocalDate.now();

    // optional — if set, this is not active
    private LocalDate endDate;
}
