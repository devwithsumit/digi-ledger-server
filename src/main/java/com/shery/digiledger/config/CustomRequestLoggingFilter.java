package com.shery.digiledger.config;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomRequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(CustomRequestLoggingFilter.class);

    // ANSI Color Codes
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_BLUE = "\u001B[34m";
    
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_YELLOW = "\u001B[33m"; // Added
    public static final String ANSI_MAGENTA = "\u001B[35m"; // Added
    public static final String ANSI_CYAN = "\u001B[36m"; // Added
    public static final String ANSI_WHITE = "\u001B[37m"; // Added

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
    		FilterChain filterChain)
            throws ServletException, IOException {

        long startTime = System.currentTimeMillis();
        String method = request.getMethod();
        String requestURI = request.getRequestURI();
        
        // You need to retrieve the actual user object here if it's available in the request attributes
        // For this example, we'll use a placeholder string for the user details
        String userDetails = "Anonymous User"; 
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() != null) {
            // NOTE: You must cast the principal to your actual UserDto/UserDetails class
            // Example assuming your principal is an object that has a helpful toString() method:
            // Object principal = authentication.getPrincipal(); 
            // userDetails = principal.toString();
            
            // For now, we keep it simple with the principal name if available:
            userDetails = authentication.getName();
        }

        // --- BEFORE REQUEST LOGGING ---
        // Format: [BEFORE] [COLOR_METHOD URI] [USER PAYLOAD]
        String beforeLog = String.format("\n[BEFORE] %s%s %s%s [USER] %s\n",
                                         ANSI_GREEN, method, requestURI, ANSI_RESET,
                                         userDetails);
        logger.info(beforeLog);

        // Process the request
        filterChain.doFilter(request, response);

        // --- AFTER REQUEST LOGGING ---
        long duration = System.currentTimeMillis() - startTime;
        int status = response.getStatus();
        
        // Use GREEN for 2xx codes, RED for 4xx/5xx codes
        String statusColor = (status >= 200 && status < 400) ? ANSI_GREEN : ANSI_RED ;

        String afterLog = String.format("\n[AFTER] %sStatus: %d%s Duration: %dms URI: %s\n",
                                        statusColor, status, ANSI_RESET, duration, requestURI);
        logger.info(afterLog);
    }
}
