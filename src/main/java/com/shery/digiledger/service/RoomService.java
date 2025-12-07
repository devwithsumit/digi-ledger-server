package com.shery.digiledger.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.shery.digiledger.dto.RoomCreationDto;
import com.shery.digiledger.dto.SuccessResponse;
import com.shery.digiledger.dto.res.RoomResponseDto;
import com.shery.digiledger.exception.ErrorResponse;
import com.shery.digiledger.exception.RoomNotFoundException;
import com.shery.digiledger.exception.UserNotFoundException;
import com.shery.digiledger.exception.room.RoomAlreadyExistsException;
import com.shery.digiledger.model.Owner;
import com.shery.digiledger.model.Room;
import com.shery.digiledger.repository.OwnerRepository;
import com.shery.digiledger.repository.RoomRepository;
import com.shery.digiledger.security.SecurityUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoomService {

	private final RoomRepository roomRepo;
	private final OwnerRepository ownerRepo;
	private final SecurityUtil securityUtil;
	private final ModelMapper modelMapper;

	public ResponseEntity<?> findById(long roomId) {

		Long ownerId = securityUtil.getCurrentUserId();
		Owner owner = ownerRepo.findById(ownerId)
				.orElseThrow(
						() -> new UserNotFoundException("No onwer profile found with id: " + ownerId));

		;

		for (Room room : owner.getRooms()) {
			if (room.getId() == roomId) {
				return ResponseEntity.ok(modelMapper.map(room, RoomResponseDto.class));
			}
		}

		// Room room = roomRepo.findById(roomId)
		// .orElseThrow(
		// ()-> new RoomNotFoundException("Room with ID " + roomId + " not found.")
		// );

		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(ErrorResponse.builder()
						.message("This room does not belongs to you")
						.status(HttpStatus.UNAUTHORIZED.value())
						.build());

	}

	public List<Room> findAllRoomsByOwnerId(Long ownerId) {

		Owner owner = ownerRepo.findById(ownerId)
				.orElseThrow(
						() -> new UserNotFoundException("No onwer profile found with id: " + ownerId));

		List<Room> rooms = owner.getRooms();

		return rooms;
	}

	@Transactional
	public Room createRoom(RoomCreationDto dto, Long currentOwnerId) {

		// 1. Fetch the Owner Entity
		// This is crucial because your Room entity requires a full Owner object, not
		// just an ID.
		Owner owner = ownerRepo.findById(currentOwnerId)
				.orElseThrow(() -> new UserNotFoundException("Owner not found for ID: " + currentOwnerId));

		List<Room> rooms = owner.getRooms();

		for (Room room : rooms) {
			if (room.getRoomNumber().equals(dto.getRoomNumber())) {
				throw new RoomAlreadyExistsException(
						"You have already created Room with room no. " + dto.getRoomNumber());
			}
		}

		// 2. Map DTO to Entity and Inject Context
		Room newRoom = Room.builder()
				.roomNumber(dto.getRoomNumber())
				.roomType(dto.getRoomType())
				.owner(owner) // <-- CRITICAL: Inject the fetched Owner entity
				.build();

		owner.getRooms().add(newRoom);

		// newRoom = roomRepo.save(newRoom);

		return newRoom;

	}

	@Transactional
	public SuccessResponse updateRoomById(long roomId, RoomCreationDto dto) {
		Room room = roomRepo.findById(roomId).orElseThrow(
				() -> new RoomNotFoundException("Update failed, Room with ID " + roomId + " not found."));

		if (dto.getRoomNumber() != null)
			room.setRoomNumber(dto.getRoomNumber());

		if (dto.getRoomType() != null)
			room.setRoomType(dto.getRoomType());

		// roomRepo.save(room); -- Not necessary the by @transaction annotation the
		// hibernate will automatically update room when successfully committed

		return SuccessResponse.builder().status(HttpStatus.OK.value())
				.data(room)
				.message("Room Updated Successfully")
				.build();
	}

	@Transactional
	public ResponseEntity<?> deleteRoomById(long roomId) {

		Long ownerId = securityUtil.getCurrentUserId();
		Owner owner = ownerRepo.findById(ownerId)
				.orElseThrow(
						() -> new UserNotFoundException("No onwer profile found with id: " + ownerId));

		;

		// Check if the room exists or not
		roomRepo.findById(roomId).orElseThrow(
				() -> new RoomNotFoundException("Deletion failed, Room with ID " + roomId + " not found."));

		Room roomToDelete = null;
		for (Room r : owner.getRooms()) {
			if (r.getId() == roomId) {
				roomToDelete = r;
				break;
			}
		}

		if (roomToDelete != null) {
			owner.getRooms().remove(roomToDelete);
			return ResponseEntity.ok(
					SuccessResponse.builder().status(HttpStatus.OK.value())
							.data(roomToDelete)
							.message("Room Deleted Successfully")
							.build());
		}

		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(ErrorResponse.builder()
						.message("This room does notbelongs to you")
						.status(HttpStatus.UNAUTHORIZED.value())
						.build());
	}
}
