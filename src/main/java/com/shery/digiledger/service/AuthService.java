package com.shery.digiledger.service;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shery.digiledger.dto.AuthResponseDto;
import com.shery.digiledger.dto.SignupRequestDto;
import com.shery.digiledger.dto.SinginRequestDto;
import com.shery.digiledger.dto.SuccessResponse;
import com.shery.digiledger.dto.UpdateUserRequestDto;
import com.shery.digiledger.dto.UserDto;
import com.shery.digiledger.dto.res.UserResponseDto;
import com.shery.digiledger.exception.UserNotFoundException;
import com.shery.digiledger.model.Owner;
import com.shery.digiledger.model.Tenant;
import com.shery.digiledger.model.User;
import com.shery.digiledger.repository.UserRepository;
import com.shery.digiledger.security.AuthUtil;
import com.shery.digiledger.security.SecurityUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
	
	
	private final AuthenticationManager authManager; // for validating password
	
	private final AuthUtil authUtil; //for generating jwt token
	
	private final UserRepository userRepo; // for fetching username /email
	
	private final PasswordEncoder passwordEncoder; //for encoding passwords
	
	private final ModelMapper modelMapper;// for model mapping
	
	private final SecurityUtil securityUtil; // for getting user from security content holder (from token)
	
	
	@Transactional
	public AuthResponseDto signupOwner(SignupRequestDto dto) {
	
		// crucial step convert email to lower case
		String email = dto.getEmail().toLowerCase();
		
//		System.out.println(email);
		
		// 1. Check if User exists by Email
		User user = userRepo.findByEmail(email).orElse(null);
		
//		System.out.println("User: " + user);
		
		if(user == null) {
			// CASE A: Brand new user
			user = User.builder()
					.email(email)
					.name(dto.getName())
					.passwordHash(passwordEncoder.encode(dto.getPassword()))
					.role(User.Role.OWNER)
					.build();
			
			
		}else {
			
			// CASE B: Existing user (maybe a Tenant) wants to become an Owner too
	        if (user.getOwnerProfile() != null) {
	            throw new IllegalArgumentException("User is already an Owner");
	        }
	        
//			throw new IllegalArgumentException("Email: " + email + " is already registered");			
		}
		
		// 2. Create the Owner Profile
	    Owner owner = Owner.builder()
	            .user(user) // Link back
	            // .electricityRate(10.0) // defaults
	            .build();
	    	    
	    System.out.println("owner: " + owner);
	    // 3. Set the profile on the User (Bi-directional)
	    user.setOwnerProfile(owner);
		
		// 4. Save (Cascade saves everything)
		user = userRepo.save(user);
		
		// 5. generate the token
		String token = authUtil.generateAccessToken(user);
		
		System.out.println("token: " + token);
	    
		// 6. get authorities
//	    List<String> roles = user.getAuthorities().stream()
//	                             .map(GrantedAuthority::getAuthority)
//	                             .toList();
	    
	    // 7. Return info so frontend can route
		return new AuthResponseDto(token, modelMapper.map(user, UserDto.class));
	}
	
	
	public AuthResponseDto signinOwner(SinginRequestDto dto) {
		
		String email = dto.getEmail().toLowerCase();
		
		// 1. Authenticate (Checks email & password in app_user)
		Authentication auth = 
				authManager.authenticate(
				new UsernamePasswordAuthenticationToken(email, dto.getPassword())
		);
		
		
		// 2. Fetch User
		User user = (User) auth.getPrincipal();
		
		
		
		// 3. Generate Token with Roles
	    // Spring Security's getAuthorities() we wrote earlier does the work here!
		String token = authUtil.generateAccessToken(user);
		
		
		// 4. Return info so frontend can route
//	    List<String> roles = user.getAuthorities().stream()
//	                             .map(GrantedAuthority::getAuthority)
//	                             .toList();
	    
		return new AuthResponseDto(token, modelMapper.map(user, UserDto.class));	}
	
	@Transactional
	public AuthResponseDto signupTenant(SignupRequestDto dto) {
	
		String email = dto.getEmail();
		
		// 1. Check if User exists by Email
		User user = userRepo.findByEmail(email).orElse(null);
		
		
		if(user == null) {
			// CASE A: Brand new user
			user = User.builder()
					.email(email)
					.name(dto.getName())
					.passwordHash(passwordEncoder.encode(dto.getPassword()))
					.role(User.Role.OWNER)
					.build();
			
		}else {
			
			// CASE B: Existing user (maybe a Tenant) wants to become an Owner too
	        if (user.getTenantProfile() != null) {
	            throw new RuntimeException("User is already a Tenant");
	        }
	        
//			throw new IllegalArgumentException("Email: " + email + " is already registered");			
		}
		
		// 2. Create the Tenant Profile
	    Tenant tenant = Tenant.builder()
	            .user(user) // Link back
	            // .electricityRate(10.0) // defaults
	            .build();
	    
	    // 3. Set the profile on the User (Bi-directional)
	    user.setTenantProfile(tenant);
	    
		
		//generate the token
		String token = authUtil.generateAccessToken(user);
		
		// 4. Save (Cascade saves everything)
	    userRepo.save(user);
	    
	 // 4. Return info so frontend can route
//	    List<String> roles = user.getAuthorities().stream()
//	                             .map(GrantedAuthority::getAuthority)
//	                             .toList();
	    
		return new AuthResponseDto(token, modelMapper.map(user, UserDto.class));
	}
	
	
	

	public AuthResponseDto signinTenant(SinginRequestDto dto) {
		
		// 1. Authenticate (Checks email & password in app_user)
		Authentication auth = 
				authManager.authenticate(
				new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
		);
		
		
		// 2. Fetch User
		User user = (User) auth.getPrincipal();
		
		
		
		// 3. Generate Token with Roles
	    // Spring Security's getAuthorities() we wrote earlier does the work here!
		String token = authUtil.generateAccessToken(user);
		
		
		// 4. Return info so frontend can route
//	    List<String> roles = user.getAuthorities().stream()
//	                             .map(GrantedAuthority::getAuthority)
//	                             .toList();
	    
		return new AuthResponseDto(token, modelMapper.map(user, UserDto.class));
	}

	

	public ResponseEntity<?> getProfileFromSecurityContextHolder() {
		
		UserDto currentUser = securityUtil.getCurrentUser();
		
		if(currentUser == null) {
			throw new UserNotFoundException("Some error occurred while fetching profile");
		}
	    
		return ResponseEntity.ok(currentUser);
		
	}


	public SuccessResponse updateUser(UpdateUserRequestDto dto) {
		
		Long id = securityUtil.getCurrentUserId();
		
		User user = userRepo.findById(id).orElseThrow();
		
		if(dto.getName() != null) user.setName(dto.getName());
		
		if(dto.getPassword() != null) 
			user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
		
		
		user = userRepo.save(user);
//		System.out.println(user);
		
		UserResponseDto responseDto = UserResponseDto.builder()
        .id(user.getId())
        .name(user.getName())
        .email(user.getEmail())
        .role(user.getRole())
        .createdAt(user.getCreatedAt())
        .isOwner(user.isOwner())
        .isTenant(user.isTenant())
        .build();
		
		return SuccessResponse
						.builder()
						.status(HttpStatus.OK.value())
						.data(responseDto)
						.message("User Updated successfully")
						.build();
	}
	
}
