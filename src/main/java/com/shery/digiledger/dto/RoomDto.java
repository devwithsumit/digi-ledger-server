package com.shery.digiledger.dto;

import lombok.Data;

@Data
public class RoomDto {

	private Long id;
	private String roomNumber;
    private String roomType;
    private Boolean isActive = true;
}
