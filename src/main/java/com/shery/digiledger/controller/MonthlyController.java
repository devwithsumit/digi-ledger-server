package com.shery.digiledger.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shery.digiledger.dto.monthly.MonthlyRecordDto;
import com.shery.digiledger.dto.monthly.MonthlyReportDto;
import com.shery.digiledger.dto.req.MonthlyUpdateRequest;
import com.shery.digiledger.dto.res.MonthlyOverviewResponse;
import com.shery.digiledger.service.MonthlyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/monthly")
public class MonthlyController {

    private final MonthlyService monthlyService;

    /**
     * Per-room view:
     * GET /monthly/room/{roomId}?year=2025
     *
     * Returns: list of MonthlyRecordDto for months that actually exist in DB.
     * Frontend will merge with fixed [1..12] months.
     */

    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<MonthlyRecordDto>> listForRoomYear(
            @PathVariable Long roomId,
            @RequestParam(required = false) Integer year) {
        List<MonthlyRecordDto> list = monthlyService.listForRoomYear(roomId, year);
        return ResponseEntity.ok(list);
    }

    /**
     * Dashboard overview:
     * GET /monthly/overview?year=2025&month=2&rentStatus=UNPAID
     *
     * - year/month optional (default = current month)
     * - rentStatus optional: PAID/UNPAID; if null, returns all
     */

    @GetMapping("/overview")
    public ResponseEntity<MonthlyOverviewResponse> overview(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) String rentStatus) {
        MonthlyOverviewResponse response = monthlyService.getMonthlyOverviewForOwner(year, month, rentStatus);
        return ResponseEntity.ok(response);
    }

    /**
     * Mark/Update monthly data for a specific room & month.
     * PUT /monthly/room/{roomId}/year/{year}/month/{month}
     *
     * Body: MonthlyUpdateRequest
     */
    @PutMapping("/room/{roomId}/year/{year}/month/{month}")
    public ResponseEntity<MonthlyRecordDto> upsertMonthlyRecord(
            @PathVariable Long roomId,
            @PathVariable Integer year,
            @PathVariable Integer month,
            @Valid @RequestBody MonthlyUpdateRequest request) {
        MonthlyRecordDto dto = monthlyService.upsertMonthlyRecord(roomId, year, month, request);
        return ResponseEntity.status(HttpStatus.OK).body(dto);
    }

    @GetMapping("/report")
    public ResponseEntity<MonthlyReportDto> monthlyReport(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        MonthlyReportDto report = monthlyService.getMonthlyReportForOwner(year, month);
        return ResponseEntity.ok(report);
    }
}
