package com.shery.digiledger.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shery.digiledger.model.OccupancyRecord;
import com.shery.digiledger.model.Room;

public interface OccupancyRecordRepository extends JpaRepository<OccupancyRecord, Long> {
	
    @Query("SELECT o FROM OccupancyRecord o WHERE o.room.id = :roomId AND o.startDate <= :date AND (o.endDate IS NULL OR o.endDate >= :date)")
    Optional<OccupancyRecord> findActiveByRoomAndDate(
            @Param("roomId") Long roomId,
            @Param("date") LocalDate date);

    List<OccupancyRecord> findByRoomIdOrderByStartDateDesc(Long roomId);
    
    List<OccupancyRecord> findByRoomOwnerId(Long ownerId);

    Optional<OccupancyRecord> findByIdAndRoomOwnerId(Long id, Long ownerId);

    boolean existsByRoomAndEndDateIsNull(Room room);

    List<OccupancyRecord> findByRoomIdAndEndDateIsNull(Long roomId);
    
 // NEW: find active occupancy for a given date (month is implied by the date)
    @Query("SELECT o FROM OccupancyRecord o " +
           "WHERE o.room.id = :roomId " +
           "AND o.startDate <= :targetDate " +
           "AND (o.endDate IS NULL OR o.endDate >= :targetDate)")
    Optional<OccupancyRecord> findActiveOnDate(
            @Param("roomId") Long roomId,
            @Param("targetDate") LocalDate targetDate
    );
    
 // for list of all active occupancies for an owner on a given date (for overview)
    @Query("SELECT o FROM OccupancyRecord o " +
           "WHERE o.room.owner.id = :ownerId " +
           "AND o.startDate <= :targetDate " +
           "AND (o.endDate IS NULL OR o.endDate >= :targetDate)")
    List<OccupancyRecord> findActiveForOwnerOnDate(
            @Param("ownerId") Long ownerId,
            @Param("targetDate") LocalDate targetDate
    );
}
