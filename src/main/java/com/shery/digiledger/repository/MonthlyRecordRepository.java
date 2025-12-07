package com.shery.digiledger.repository;

import com.shery.digiledger.model.MonthlyRecord;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MonthlyRecordRepository extends JpaRepository<MonthlyRecord, Long> {

        Optional<MonthlyRecord> findByRoomIdAndYearAndMonth(Long roomId, Integer year, Integer month);

        @Query("SELECT m FROM MonthlyRecord m WHERE m.room.id = :roomId ORDER BY m.year DESC, m.month DESC")
        List<MonthlyRecord> findAllByRoomIdOrderByYearDescMonthDesc(@Param("roomId") Long roomId);

        @Query("SELECT m FROM MonthlyRecord m WHERE m.room.id = :roomId AND (m.year < :year OR (m.year = :year AND m.month < :month)) ORDER BY m.year DESC, m.month DESC")
        List<MonthlyRecord> findPreviousRecords(
                        @Param("roomId") Long roomId,
                        @Param("year") Integer year,
                        @Param("month") Integer month,
                        Pageable pageable);

        // All records for an owner & specific year+month
        @Query("SELECT m FROM MonthlyRecord m " +
                        "WHERE m.room.owner.id = :ownerId " +
                        "AND m.year = :year AND m.month = :month")
        List<MonthlyRecord> findByOwnerAndYearAndMonth(
                        @Param("ownerId") Long ownerId,
                        @Param("year") Integer year,
                        @Param("month") Integer month);

        // All records for a room & year (for per-room view)
        @Query("SELECT m FROM MonthlyRecord m " +
                        "WHERE m.room.id = :roomId AND m.year = :year " +
                        "ORDER BY m.month ASC")
        List<MonthlyRecord> findByRoomIdAndYearOrderByMonthAsc(
                        @Param("roomId") Long roomId,
                        @Param("year") Integer year);
}
