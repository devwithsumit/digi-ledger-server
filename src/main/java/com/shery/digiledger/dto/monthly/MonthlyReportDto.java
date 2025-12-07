// src/main/java/com/shery/digiledger/dto/monthly/MonthlyReportDto.java
package com.shery.digiledger.dto.monthly;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class MonthlyReportDto {
    private int year;
    private int month;
    private int totalTenants;
    private int paidTenants;
    private int unpaidTenants;
    private BigDecimal expectedRent;
    private BigDecimal collectedRent;
    private BigDecimal expectedElectricityBill;
    private BigDecimal collectedElectricityBill;
}