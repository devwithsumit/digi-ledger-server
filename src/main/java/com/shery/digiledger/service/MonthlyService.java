package com.shery.digiledger.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.shery.digiledger.dto.monthly.MonthlyOverviewItemDto;
import com.shery.digiledger.dto.monthly.MonthlyRecordDto;
import com.shery.digiledger.dto.monthly.MonthlyReportDto;
import com.shery.digiledger.dto.monthly.MonthlySummaryDto;
import com.shery.digiledger.dto.req.MonthlyUpdateRequest;
import com.shery.digiledger.dto.res.MonthlyOverviewResponse;
import com.shery.digiledger.exception.RoomNotFoundException;
import com.shery.digiledger.model.MonthlyRecord;
import com.shery.digiledger.model.OccupancyRecord;
import com.shery.digiledger.model.Owner;
import com.shery.digiledger.model.Room;
import com.shery.digiledger.repository.MonthlyRecordRepository;
import com.shery.digiledger.repository.OccupancyRecordRepository;
import com.shery.digiledger.repository.OwnerRepository;
import com.shery.digiledger.repository.RoomRepository;
import com.shery.digiledger.security.SecurityUtil;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MonthlyService {

    private final MonthlyRecordRepository monthlyRecordRepository;
    private final RoomRepository roomRepository;
    private final OwnerRepository ownerRepository;
    private final OccupancyRecordRepository occupancyRecordRepository;
    private final SecurityUtil securityUtil;
    private final ModelMapper modelMapper;

    @PostConstruct // for model mapper dtos
    private void configureModelMapper() {
        // Explicit configuration for nested Room fields:
        modelMapper.typeMap(MonthlyRecord.class, MonthlyRecordDto.class).addMappings(mapper -> {
            mapper.map(src -> src.getRoom().getId(), MonthlyRecordDto::setRoomId);
            mapper.map(src -> src.getRoom().getRoomNumber(), MonthlyRecordDto::setRoomNumber);
            mapper.map(src -> src.getPreviousUnit(), MonthlyRecordDto::setPreviousUnit);
            mapper.map(src -> src.getElectricityBill(), MonthlyRecordDto::setElectricityBill);
            mapper.map(src -> src.getPaymentDate(), MonthlyRecordDto::setPaymentDate);
        });
        // Optional: Can add configuration for OccupancyRecord -> MonthlyOverviewItemDto
        // here too
        modelMapper.createTypeMap(OccupancyRecord.class, MonthlyOverviewItemDto.class)
                .addMapping(src -> src.getRoom().getId(), MonthlyOverviewItemDto::setRoomId)
                .addMapping(src -> src.getRoom().getRoomNumber(), MonthlyOverviewItemDto::setRoomNumber);

        // MonthlyRecord → MonthlyOverviewItemDto (extra fields)
        modelMapper.typeMap(MonthlyRecord.class, MonthlyOverviewItemDto.class).addMappings(mapper -> {
            mapper.map(src -> src.getPreviousUnit(), MonthlyOverviewItemDto::setPreviousUnit);
            mapper.map(src -> src.getElectricityBill(), MonthlyOverviewItemDto::setElectricityBill);
            mapper.map(src -> src.getPaymentDate(), MonthlyOverviewItemDto::setPaymentDate);
        });
    }
    /*
     * ==========================
     * Helper methods
     * ==========================
     */

    private MonthlyRecordDto toDto(MonthlyRecord record) {
        return modelMapper.map(record, MonthlyRecordDto.class);
    }

    private MonthlyOverviewItemDto buildOverviewItem(
            OccupancyRecord occ,
            MonthlyRecord recordOrNull,
            Owner owner,
            int year,
            int month) {
        MonthlyOverviewItemDto dto = new MonthlyOverviewItemDto();

        // Use mapper for the simple OccupancyRecord fields
        modelMapper.map(occ, dto);

        dto.setYear(year);
        dto.setMonth(month);

        if (recordOrNull != null) {
            // Use mapper for simple MonthlyRecord fields too
            modelMapper.map(recordOrNull, dto);

            // Handle conditional/default logic separately
            dto.setRentStatus(Optional.ofNullable(recordOrNull.getRentStatus()).orElse("UNPAID"));
            dto.setElectricityStatus(Optional.ofNullable(recordOrNull.getElectricityStatus()).orElse("UNPAID"));
            dto.setHasPersistedRecord(true);
        } else {
            // default "virtual" record: no MonthlyRecord row yet (Business logic stays
            // manual)
            dto.setRentStatus("UNPAID");
            dto.setElectricityStatus("UNPAID");
            dto.setRentSnapshot(occ.getRentAmount());
            dto.setElectricityRate(owner.getElectricityRate());
            dto.setCurrentUnit(null);
            dto.setNotes(null);
            dto.setHasPersistedRecord(false);
        }

        return dto;
    }

    // to update the field which are provided
    private void applyUpdateToRecord(MonthlyRecord record, MonthlyUpdateRequest req) {
        if (req.getRentStatus() != null) {
            record.setRentStatus(req.getRentStatus());
        }
        if (req.getElectricityStatus() != null) {
            record.setElectricityStatus(req.getElectricityStatus());
        }
        if (req.getCurrentUnit() != null) {
            record.setCurrentUnit(req.getCurrentUnit());
        }
        if (req.getElectricityRate() != null) {
            record.setElectricityRate(req.getElectricityRate());
        }
        if (req.getRentSnapshot() != null) {
            record.setRentSnapshot(req.getRentSnapshot());
        }
        if (req.getNotes() != null) {
            record.setNotes(req.getNotes());
        }
    }

    private Room getOwnerRoomOrThrow(Long roomId, Long ownerId) {
        return roomRepository.findByIdAndOwnerId(roomId, ownerId)
                .orElseThrow(() -> new RoomNotFoundException("Room not found for current owner: " + roomId));
    }

    /*
     * ==========================
     * Public methods
     * ==========================
     */

    /**
     * List all months (1–12) for a room in a given year.
     * Only months with a persisted MonthlyRecord are returned as records.
     * Frontend will show 12 month slots & merge by month.
     */

    public List<MonthlyRecordDto> listForRoomYear(Long roomId, Integer year) {
        Long ownerId = securityUtil.getCurrentUserId();
        getOwnerRoomOrThrow(roomId, ownerId); // auth check

        List<MonthlyRecord> list = monthlyRecordRepository.findByRoomIdAndYearOrderByMonthAsc(roomId, year);
        return list.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Owner dashboard: for a given year & month, returns:
     * - all active occupancies (tenants) for that month
     * - merged with MonthlyRecord if exists
     * - summary counts (paid/unpaid)
     *
     * - If rentStatusFilter is not null (PAID/UNPAID), filter by that status.
     */

    public MonthlyOverviewResponse getMonthlyOverviewForOwner(Integer year, Integer month, String rentStatusFilter) {
        Long ownerId = securityUtil.getCurrentUserId();

        if (year == null || month == null) {
            LocalDate now = LocalDate.now();
            year = (year == null) ? now.getYear() : year;
            month = (month == null) ? now.getMonthValue() : month;
        }

        LocalDate targetDate = LocalDate.of(year, month, 1);

        Owner owner = ownerRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner profile not found: " + ownerId));

        // 1. All active occupancies for this owner in this month
        List<OccupancyRecord> occupancies = occupancyRecordRepository.findActiveForOwnerOnDate(ownerId, targetDate);

        if (occupancies.isEmpty()) {
            // Use ModelMapper for simple DTO creation/mapping
            MonthlyOverviewResponse res = new MonthlyOverviewResponse();
            res.setYear(year);
            res.setMonth(month); // Maps year and month if fields match name/type

            MonthlySummaryDto summary = modelMapper.map(targetDate, MonthlySummaryDto.class);
            summary.setTotalTenants(0);
            // set paid/unpaid counts to 0 manually

            res.setRecords(Collections.emptyList());
            res.setSummary(summary);
            return res;
        }

        // 2. Load all MonthlyRecords for this owner & month in one shot
        List<MonthlyRecord> records = monthlyRecordRepository.findByOwnerAndYearAndMonth(ownerId, year, month);

        Map<Long, MonthlyRecord> recordByRoomId = records.stream()
                .collect(Collectors.toMap(r -> r.getRoom().getId(), r -> r));

        // 3. Build overview items (Loop remains manual due to complex logic)
        List<MonthlyOverviewItemDto> items = new ArrayList<>();
        int paidCount = 0;
        int unpaidCount = 0;

        for (OccupancyRecord occ : occupancies) {
            Long roomId = occ.getRoom().getId();
            MonthlyRecord record = recordByRoomId.get(roomId);

            MonthlyOverviewItemDto item = buildOverviewItem(occ, record, owner, year, month);

            // Filter logic remains the same
            if (rentStatusFilter != null && !rentStatusFilter.equalsIgnoreCase(item.getRentStatus())) {
                continue;
            }

            if ("PAID".equalsIgnoreCase(item.getRentStatus())) {
                paidCount++;
            } else {
                unpaidCount++;
            }

            items.add(item);
        }

        // 4. Summary: Use ModelMapper to reduce boilerplate
        MonthlySummaryDto summary = new MonthlySummaryDto();
        summary.setYear(year);
        summary.setMonth(month);
        summary.setTotalTenants(items.size());
        summary.setPaidCount(paidCount);
        summary.setUnpaidCount(unpaidCount);

        // 5. Response: Use ModelMapper to reduce boilerplate
        MonthlyOverviewResponse res = new MonthlyOverviewResponse();
        res.setYear(year);
        res.setMonth(month); // Maps year/month
        res.setRecords(items);
        res.setSummary(summary);

        return res;
    }

    /**
     * Create or update MonthlyRecord for a room & month.
     * - Ensures room belongs to current owner
     * - If record doesn't exist, creates with sensible defaults:
     * rentSnapshot = active occupancy rentAmount (if any)
     * electricityRate = owner's electricityRate
     */
    @Transactional
    public MonthlyRecordDto upsertMonthlyRecord(Long roomId, Integer year, Integer month,
            MonthlyUpdateRequest request) {
        Long ownerId = securityUtil.getCurrentUserId();
        Room room = getOwnerRoomOrThrow(roomId, ownerId);

        if (year == null || month == null) {
            LocalDate now = LocalDate.now();
            year = (year == null) ? now.getYear() : year;
            month = (month == null) ? now.getMonthValue() : month;
        }

        LocalDate targetDate = LocalDate.of(year, month, 1);

        Optional<MonthlyRecord> existingOpt = monthlyRecordRepository
                .findByRoomIdAndYearAndMonth(roomId, year, month);

        MonthlyRecord entity;
        String oldRentStatus = null;
        if (existingOpt.isPresent()) {
            entity = existingOpt.get();
            oldRentStatus = entity.getRentStatus();
        } else {
            entity = new MonthlyRecord();
            entity.setRoom(room);
            entity.setYear(year);
            entity.setMonth(month);

            // defaults
            entity.setRentStatus("UNPAID");
            entity.setElectricityStatus("UNPAID");

            // snapshot rent from active occupancy (if any)
            OccupancyRecord activeOcc = occupancyRecordRepository
                    .findActiveOnDate(roomId, targetDate)
                    .orElse(null);
            if (activeOcc != null) {
                entity.setRentSnapshot(activeOcc.getRentAmount());
            }

            // default electricity rate from owner
            Owner owner = room.getOwner();
            if (owner != null && owner.getElectricityRate() != null) {
                entity.setElectricityRate(owner.getElectricityRate());
            } else {
                entity.setElectricityRate(BigDecimal.TEN);
            }
        }

        // --- Feature 2: Electricity bill calculation ---
        boolean updateElectricity = request.getCurrentUnit() != null || request.getElectricityRate() != null;
        if (updateElectricity) {
            Integer currentUnit = request.getCurrentUnit() != null ? request.getCurrentUnit() : entity.getCurrentUnit();
            BigDecimal electricityRate = request.getElectricityRate() != null ? request.getElectricityRate()
                    : entity.getElectricityRate();
            // Find previous record
            MonthlyRecord prev = monthlyRecordRepository
                    .findPreviousRecords(roomId, year, month, PageRequest.of(0, 1))
                    .stream().findFirst().orElse(null);

            int previousUnit = (prev != null && prev.getCurrentUnit() != null) ? prev.getCurrentUnit() : 0;
            entity.setPreviousUnit(previousUnit);

            if (currentUnit != null && electricityRate != null) {
                int unitsUsed = currentUnit - previousUnit;
                if (unitsUsed < 0) {
                    throw new IllegalArgumentException(
                            "Current meter reading cannot be less than previous month's reading");
                }
                BigDecimal bill = electricityRate.multiply(BigDecimal.valueOf(unitsUsed));
                entity.setElectricityBill(bill);
            } else {
                entity.setElectricityBill(null);
            }
        }

        // apply update
        applyUpdateToRecord(entity, request);

        // --- Feature 1: Prevent marking rent PAID before occupancy start, set
        // paymentDate ---
        if ("PAID".equalsIgnoreCase(entity.getRentStatus())) {
            OccupancyRecord occ = occupancyRecordRepository.findActiveOnDate(roomId, targetDate)
                    .orElse(null);
            if (occ == null || occ.getStartDate().isAfter(targetDate)) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST,
                        "Cannot mark rent paid before occupancy start date");
            }
            // If rentStatus changed from UNPAID to PAID, set paymentDate
            if (oldRentStatus == null || "UNPAID".equalsIgnoreCase(oldRentStatus)) {
                entity.setPaymentDate(LocalDate.now());
            }
            // If electricityBill is null, require meter reading
            if (entity.getElectricityBill() == null) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "Please update meter reading first");
            }
        } else {
            // If rentStatus is not PAID, clear paymentDate
            entity.setPaymentDate(null);
        }

        MonthlyRecord saved = monthlyRecordRepository.save(entity);
        return toDto(saved);
    }

    public MonthlyReportDto getMonthlyReportForOwner(Integer year, Integer month) {
        Long ownerId = securityUtil.getCurrentUserId();

        if (year == null || month == null) {
            LocalDate now = LocalDate.now();
            year = (year == null) ? now.getYear() : year;
            month = (month == null) ? now.getMonthValue() : month;
        }
        LocalDate targetDate = LocalDate.of(year, month, 1);

        List<OccupancyRecord> occupancies = occupancyRecordRepository.findActiveForOwnerOnDate(ownerId, targetDate);
        List<MonthlyRecord> records = monthlyRecordRepository.findByOwnerAndYearAndMonth(ownerId, year, month);

        Map<Long, MonthlyRecord> recordByRoomId = records.stream()
                .collect(Collectors.toMap(r -> r.getRoom().getId(), r -> r));

        int totalTenants = occupancies.size();
        int paidTenants = 0;
        int unpaidTenants = 0;
        BigDecimal expectedRent = BigDecimal.ZERO;
        BigDecimal collectedRent = BigDecimal.ZERO;
        BigDecimal expectedElectricityBill = BigDecimal.ZERO;
        BigDecimal collectedElectricityBill = BigDecimal.ZERO;

        for (OccupancyRecord occ : occupancies) {
            Long roomId = occ.getRoom().getId();
            expectedRent = expectedRent.add(occ.getRentAmount() != null ? occ.getRentAmount() : BigDecimal.ZERO);

            MonthlyRecord rec = recordByRoomId.get(roomId);
            if (rec != null) {
                // Rent
                if ("PAID".equalsIgnoreCase(rec.getRentStatus())) {
                    paidTenants++;
                    collectedRent = collectedRent
                            .add(rec.getRentSnapshot() != null ? rec.getRentSnapshot() : BigDecimal.ZERO);
                } else {
                    unpaidTenants++;
                }
                // Electricity
                if (rec.getElectricityBill() != null) {
                    expectedElectricityBill = expectedElectricityBill.add(rec.getElectricityBill());
                    if ("PAID".equalsIgnoreCase(rec.getElectricityStatus())) {
                        collectedElectricityBill = collectedElectricityBill.add(rec.getElectricityBill());
                    }
                }
            } else {
                unpaidTenants++;
                // No record: treat as 0 bill
            }
        }

        MonthlyReportDto dto = new MonthlyReportDto();
        dto.setYear(year);
        dto.setMonth(month);
        dto.setTotalTenants(totalTenants);
        dto.setPaidTenants(paidTenants);
        dto.setUnpaidTenants(unpaidTenants);
        dto.setExpectedRent(expectedRent);
        dto.setCollectedRent(collectedRent);
        dto.setExpectedElectricityBill(expectedElectricityBill);
        dto.setCollectedElectricityBill(collectedElectricityBill);

        return dto;
    }

}
