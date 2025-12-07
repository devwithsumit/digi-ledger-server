package com.shery.digiledger.config;



import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Custom handler for 401 Unauthorized errors when an unauthenticated user 
 * attempts to access a protected resource. This catches AuthenticationException 
 * thrown by the filter chain.
 */
@Component
public class DelegatingAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final HandlerExceptionResolver resolver;

    public DelegatingAuthenticationEntryPoint(HandlerExceptionResolver handlerExceptionResolver) {
        this.resolver = handlerExceptionResolver;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        // 1. Set the exception on the request
        request.setAttribute("jakarta.servlet.error.exception", authException);
        request.setAttribute("jakarta.servlet.error.status_code", HttpServletResponse.SC_UNAUTHORIZED);
        
        // 2. Delegate the error processing to Spring MVC (the @RestControllerAdvice)
        resolver.resolveException(request, response, null, authException);
    }
}