package com.shery.digiledger.dto.res;

import java.time.Instant;

import com.shery.digiledger.model.User;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class UserResponseDto {
	private Long id;
    private String name;
    private String email;
    private User.Role role;
    private Instant createdAt;
    private boolean isOwner; // Include helper methods if needed
    private boolean isTenant;
}
