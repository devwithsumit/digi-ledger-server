package com.shery.digiledger.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.shery.digiledger.dto.UserDto;

//Example SecurityUtil.java
@Service
public class SecurityUtil {

	 /**
	  * Retrieves the User object (principal) from the Spring Security Context.
	  * @return The authenticated User object.
	  * @throws IllegalStateException if the user is not authenticated or principal is not a User.
	  */
	 public UserDto getCurrentUser() {
	     Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
	
	     if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
	         throw new IllegalStateException("No authenticated user found in the security context.");
	     }
	
	     Object principal = authentication.getPrincipal();
	
	     if (principal instanceof UserDto user) {
	         return user;
	     }
	
	     // Handle cases where the principal might be a String (username) for non-fully authenticated sessions
	     // If this happens, you should use the username to fetch the full User object from the DB.
	     throw new IllegalStateException("Principal is not of type User.");
	 }
	 
	 public Long getCurrentUserId() {
	     return getCurrentUser().getId(); // Assuming your User object has a getId() method
	 }
}