package com.shery.digiledger.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shery.digiledger.dto.AuthResponseDto;
import com.shery.digiledger.dto.SignupRequestDto;
import com.shery.digiledger.dto.SinginRequestDto;
import com.shery.digiledger.dto.UpdateUserRequestDto;
import com.shery.digiledger.service.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@GetMapping
	public ResponseEntity<?> test() {

		Map<String, Object> map = new HashMap<>();
		map.put("message", "Auth route is working");
		map.put("status", HttpStatus.OK.value());
		return ResponseEntity.status(HttpStatus.OK)
				.body(map);
	}

	@GetMapping("/signin")
	public ResponseEntity<String> signinTest(
			@RequestBody SinginRequestDto singinRequestDto) {
		return ResponseEntity.ok("Sign in Test");
	}

	@PostMapping("/owner/signup")
	public ResponseEntity<AuthResponseDto> signupOwner(
			@RequestBody SignupRequestDto signupRequestDto) {
		return ResponseEntity.ok(authService.signupOwner(signupRequestDto));
	}

	@PostMapping("/owner/signin")
	public ResponseEntity<AuthResponseDto> signinOwner(
			@RequestBody SinginRequestDto singinRequestDto) {
		return ResponseEntity.ok(authService.signinOwner(singinRequestDto));
	}

	@PostMapping("/tenant/signup")
	public ResponseEntity<AuthResponseDto> signupTenant(
			@RequestBody SignupRequestDto signupRequestDto) {

		return ResponseEntity.ok(authService.signupTenant(signupRequestDto));
	}

	@PostMapping("/tenant/signin")
	public ResponseEntity<AuthResponseDto> signinTenant(
			@RequestBody SinginRequestDto singinRequestDto) {
		return ResponseEntity.ok(authService.signinTenant(singinRequestDto));
	}

	@PutMapping("/user")
	public ResponseEntity<?> updateUser(
			@RequestBody UpdateUserRequestDto dto) {
		return ResponseEntity.ok(authService.updateUser(dto));
	}

	@GetMapping("/owner/profile")
	public ResponseEntity<?> getProfile() {
		// The 'user' object is the same principal object stored in the JWTFilter
		return authService.getProfileFromSecurityContextHolder();
	}
}
