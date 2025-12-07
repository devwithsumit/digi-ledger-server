package com.shery.digiledger.dto.monthly;

import lombok.Data;

@Data
public class MonthlySummaryDto {

    private Integer year;
    private Integer month;

    private int totalTenants;
    private int paidCount;
    private int unpaidCount;
}
