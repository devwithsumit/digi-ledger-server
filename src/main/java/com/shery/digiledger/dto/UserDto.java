package com.shery.digiledger.dto;

import java.time.Instant;

import com.shery.digiledger.model.User.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {
	
    private Long id;
	
	 private String name;

    private String email;

    private Instant createdAt;
    
    private Role role;	
}
