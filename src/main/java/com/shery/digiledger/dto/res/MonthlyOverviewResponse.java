package com.shery.digiledger.dto.res;


import java.util.List;

import com.shery.digiledger.dto.monthly.MonthlyOverviewItemDto;
import com.shery.digiledger.dto.monthly.MonthlySummaryDto;

import lombok.Data;

@Data
public class MonthlyOverviewResponse {

    private Integer year;
    private Integer month;

    private List<MonthlyOverviewItemDto> records;

    private MonthlySummaryDto summary;
}
