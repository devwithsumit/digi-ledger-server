package com.shery.digiledger.dto.monthly;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import lombok.Data;

/**
 * TODO: Add new fields for billing:
 * previousUnit: number | null
 * electricityBill: number | null
 * paymentDate: string | null
 */

@Data
public class MonthlyRecordDto {

    private Long id;

    private Long roomId;
    private String roomNumber;

    private Integer year;
    private Integer month; // 1-12

    private Integer currentUnit;
    private BigDecimal electricityRate;
    private BigDecimal rentSnapshot;

    private String rentStatus; // "PAID" / "UNPAID"
    private String electricityStatus; // "PAID" / "UNPAID"

    private Integer previousUnit; // snapshot from previous month
    private BigDecimal electricityBill; // (current - previous) * rate
    private LocalDate paymentDate; // set when rent marked PAID
    
    private String notes;

    private Instant createdAt;
    private Instant updatedAt;
}
