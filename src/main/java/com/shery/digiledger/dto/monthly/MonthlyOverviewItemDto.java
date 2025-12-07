package com.shery.digiledger.dto.monthly;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

/**
 * TODO: Add new fields for billing:
 * previousUnit: number | null
 * electricityBill: number | null
 * paymentDate: string | null
 */

@Data
public class MonthlyOverviewItemDto {

    private Long roomId;
    private String roomNumber;

    private Long occupancyId;
    private String tenantName;
    private String phone;
    private Integer peopleCount;
    private BigDecimal rentAmount; // from OccupancyRecord

    private Integer year;
    private Integer month;
    
    private Integer previousUnit; // snapshot from previous month
    private BigDecimal electricityBill; // (current - previous) * rate
    private LocalDate paymentDate; // set when rent marked PAID

    private String rentStatus; // PAID / UNPAID (virtual UNPAID if record missing)
    private String electricityStatus; // PAID / UNPAID

    private BigDecimal rentSnapshot; // from record or default = rentAmount
    private BigDecimal electricityRate; // from record or default = owner.electricityRate
    private Integer currentUnit; // may be null

    private String notes;

    private boolean hasPersistedRecord; // true = row comes from MonthlyRecord; false = virtual
}
