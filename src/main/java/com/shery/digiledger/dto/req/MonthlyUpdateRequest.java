package com.shery.digiledger.dto.req;


import java.math.BigDecimal;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class MonthlyUpdateRequest {

    // OPTIONAL – only non-null fields will be updated
    @Pattern(regexp = "PAID|UNPAID", message = "rentStatus must be PAID or UNPAID")
    private String rentStatus;

    @Pattern(regexp = "PAID|UNPAID", message = "electricityStatus must be PAID or UNPAID")
    private String electricityStatus;

    private Integer currentUnit;
    private BigDecimal electricityRate;
    private BigDecimal rentSnapshot;

    private String notes;
}
