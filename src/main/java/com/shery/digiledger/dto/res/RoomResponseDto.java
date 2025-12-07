package com.shery.digiledger.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor // Add if you need a default constructor
@AllArgsConstructor
public class RoomResponseDto {
	private Long id;
    private String roomNumber;
    private String roomType;
    private String ownerName; // Only send the name, not the whole Owner object!
    private Long ownerId;
    private Boolean isActive;
}
