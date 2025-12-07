package com.shery.digiledger.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDto {

	private String token;
	private UserDto user;
	// private List<String> roles;
	private final String message = "Authentication Successfully";
}
