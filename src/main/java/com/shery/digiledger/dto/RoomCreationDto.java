package com.shery.digiledger.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor @NoArgsConstructor
public class RoomCreationDto {
	
    private String roomNumber;
    private String roomType;
}
