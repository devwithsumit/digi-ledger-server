package com.shery.digiledger.dto.occupancy;


import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import lombok.Data;

@Data
public class OccupancyResponseDto {
    private Long id;
    private Long roomId;
    private String roomNumber;
    private String tenantName;
    private String phone;
    private Integer peopleCount;
    private BigDecimal rentAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private Instant createdAt;
}
