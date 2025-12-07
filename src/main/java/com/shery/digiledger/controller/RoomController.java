package com.shery.digiledger.controller;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shery.digiledger.dto.RoomCreationDto;
import com.shery.digiledger.dto.RoomDto;
import com.shery.digiledger.model.Room;
import com.shery.digiledger.security.SecurityUtil;
import com.shery.digiledger.service.RoomService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class RoomController {


    private final RoomService roomService;
    private final SecurityUtil securityUtil;
    private final ModelMapper modelMapper;

    @GetMapping
    public ResponseEntity<List<Room>> listRoomsOfOwner(){
    	
    	Long onwerId = securityUtil.getCurrentUserId();
    	
        return ResponseEntity.ok(roomService.findAllRoomsByOwnerId(onwerId));
    }

    @PostMapping
    public ResponseEntity<?> createRoom(@RequestBody RoomCreationDto roomCreationDto){
    	
    	Long currentOwnerId = securityUtil.getCurrentUserId();
    	
    	// 2. Call the Service layer
    	Room createdRoom = roomService.createRoom(roomCreationDto, currentOwnerId);
    	
    	// 3. Convert the saved Entity back to a DTO for the response
    	// In a real app, you would use a separate mapper/constructor here 
    	// to convert Room -> RoomDto
    	RoomDto responseDto = modelMapper.map(createdRoom, RoomDto.class);
    	
    	System.out.println(responseDto);
    	return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }
    
    @GetMapping("/{roomId}")
    public ResponseEntity<?> findRoomById(@PathVariable long roomId){
        return roomService.findById(roomId);
    }
    
    
    @PutMapping("/{roomId}")
    public ResponseEntity<?> updateRoomById(@PathVariable long roomId,
    		@RequestBody RoomCreationDto dto){
        return ResponseEntity.ok(roomService.updateRoomById(roomId, dto));
    }
    
    @DeleteMapping("/{roomId}")
    public ResponseEntity<?> deleteRoomById(@PathVariable long roomId){
        return roomService.deleteRoomById(roomId);
    }
}
