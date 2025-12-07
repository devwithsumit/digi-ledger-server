package com.shery.digiledger.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.shery.digiledger.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class AuthUtil {

	
	@Value("${jwt.secretKey}")
	private String jwtSecretKey;
	
	private SecretKey getSecretKey() {
		return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
		
	}
	public String generateAccessToken(User user) {
		
		return Jwts.builder()
				.setSubject(user.getUsername().toLowerCase())
				.claim("userId", user.getId().toString())
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
				.signWith(getSecretKey())
				.compact();
	}
	
	public String getEmailFromToken(String token) {
		
		Claims claims = Jwts.parserBuilder() // Start parsing
			.setSigningKey(getSecretKey())   // Set the key used for signing
			.build()
			.parseClaimsJws(token)           // Parse the token and validate signature
			.getBody();                      // Get the claims payload (Body)
		
		// The subject of the token is the username/email you set in generateAccessToken
		return claims.getSubject();
	}
	
	
	// Optional: Add a validation method as well
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSecretKey()).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            // Log the exception (ExpiredJwtException, MalformedJwtException, SignatureException, etc.)
            System.err.println("JWT validation failed: " + e.getMessage()); 
            return false;
        }
    }
}
