package com.shery.digiledger.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.shery.digiledger.dto.SuccessResponse;
import com.shery.digiledger.dto.occupancy.OccupancyCreationDto;
import com.shery.digiledger.dto.occupancy.OccupancyResponseDto;
import com.shery.digiledger.exception.RoomNotFoundException;
import com.shery.digiledger.exception.occupancy.OccupancyAlreadyExistsException;
import com.shery.digiledger.exception.occupancy.OccupancyNotFoundException;
import com.shery.digiledger.model.OccupancyRecord;
import com.shery.digiledger.model.Owner;
import com.shery.digiledger.model.Room;
import com.shery.digiledger.repository.OccupancyRecordRepository;
import com.shery.digiledger.repository.OwnerRepository;
import com.shery.digiledger.repository.RoomRepository;
import com.shery.digiledger.security.SecurityUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OccupancyService {
	
	private final OccupancyRecordRepository occupancyRepo;
    private final RoomRepository roomRepo;
    private final OwnerRepository ownerRepo;
    private final SecurityUtil securityUtil;
    private final ModelMapper modelMapper;
	
    private OccupancyResponseDto toDto(OccupancyRecord r) {
    	OccupancyResponseDto dto = modelMapper.map(r, OccupancyResponseDto.class);
    	dto.setRoomId(r.getRoom().getId());
    	dto.setRoomNumber(r.getRoom().getRoomNumber());
    	return dto;
    }
    
    
    public List<OccupancyResponseDto> listOccupanciesForOwner() {
        Long ownerId = securityUtil.getCurrentUserId();
        List<OccupancyRecord> list = occupancyRepo.findByRoomOwnerId(ownerId);
        return list.stream()
                .map(r -> toDto(r))
                .collect(Collectors.toList());
    }
    
    @Transactional
    public OccupancyResponseDto createOccupancy(OccupancyCreationDto dto) {
        Long ownerId = securityUtil.getCurrentUserId();
        Room room = roomRepo.findById(dto.getRoomId())
                .orElseThrow(() -> new RoomNotFoundException("Room not found: " + dto.getRoomId()));

        // check owner owns this room
        Owner owner = ownerRepo.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner profile not found: " + ownerId));

        if (!room.getOwner().getId().equals(owner.getId())) {
            throw new RoomNotFoundException("Room does not belong to current owner");
        }

        // ensure room is empty (no active occupancy)
        // from the occupancy table it will check for roomId and if the End Date is not null means any active occupancy is already present there
        if (occupancyRepo.existsByRoomAndEndDateIsNull(room)) {
            throw new OccupancyAlreadyExistsException("Room already has an active occupancy");
        }

        OccupancyRecord entity = new OccupancyRecord();
        room.setIsActive(true);
        entity.setRoom(room);
        entity.setTenantName(dto.getTenantName());
        entity.setPhone(dto.getPhone());
        entity.setPeopleCount(dto.getPeopleCount());
        entity.setRentAmount(dto.getRentAmount());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());

        OccupancyRecord saved = occupancyRepo.save(entity);
        return toDto(saved);
    }
    
    @Transactional
    public ResponseEntity<?> updateOccupancy(long id, OccupancyCreationDto dto) {
        Long ownerId = securityUtil.getCurrentUserId();
        OccupancyRecord rec = occupancyRepo.findByIdAndRoomOwnerId(id, ownerId)
                .orElseThrow(() -> new OccupancyNotFoundException("Occupancy not found: " + id));

        // if room change requested, ensure new room is owned and empty
        if (!rec.getRoom().getId().equals(dto.getRoomId())) {
        	
            Room newRoom = roomRepo.findById(dto.getRoomId())
                    .orElseThrow(() -> new RoomNotFoundException("Room not found: " + dto.getRoomId()));
            
            if (!newRoom.getOwner().getId().equals(ownerId)) {
                throw new RoomNotFoundException("Room not owned by user");
            }
            if (occupancyRepo.existsByRoomAndEndDateIsNull(newRoom)) {
                throw new OccupancyAlreadyExistsException("Target room already occupied");
            }
            rec.getRoom().setIsActive(false);
            newRoom.setIsActive(true);
            rec.setRoom(newRoom);
        }

        rec.setTenantName(dto.getTenantName());
        rec.setPhone(dto.getPhone());
        rec.setPeopleCount(dto.getPeopleCount());
        rec.setRentAmount(dto.getRentAmount());
        rec.setStartDate(dto.getStartDate());
        rec.setEndDate(dto.getEndDate());
        
        // iF end date is updated and it is before or today
        if (dto.getEndDate() != null && !dto.getEndDate().isAfter(LocalDate.now())) {
        	rec.getRoom().setIsActive(false);
        }else {
        	rec.getRoom().setIsActive(true);
        }
        
        OccupancyRecord updated = occupancyRepo.save(rec);
        
        OccupancyResponseDto resDto = toDto(updated);
        
        return ResponseEntity.ok(
        		SuccessResponse.builder()
        		.status(200)
        		.message("Occupancy Updated successfully")
        		.data(resDto)
        		.build()
        		);
    }
    
    public OccupancyResponseDto findById(long id) {
        Long ownerId = securityUtil.getCurrentUserId();
        return occupancyRepo.findByIdAndRoomOwnerId(id, ownerId)
                .map(this::toDto)
                .orElseThrow(() -> new OccupancyNotFoundException("Occupancy not found: " + id));
    }
    
    @Transactional
    public ResponseEntity<?> deleteOccupancy(long id) {
        Long ownerId = securityUtil.getCurrentUserId();
        
        OccupancyRecord rec = occupancyRepo.findByIdAndRoomOwnerId(id, ownerId)
                .orElseThrow(() -> new OccupancyNotFoundException("Occupancy not found: " + id));
        
        rec.getRoom().setIsActive(false);
        occupancyRepo.delete(rec);
        
        return ResponseEntity.ok(
        		SuccessResponse.builder()
        		.status(200)
        		.message("Occupancy deleted successfully")
        		.data(rec)
        		.build()
        		);
    }


	public ResponseEntity<?> endOccupancy(long id) {
		
		return null;
	}
	
}
