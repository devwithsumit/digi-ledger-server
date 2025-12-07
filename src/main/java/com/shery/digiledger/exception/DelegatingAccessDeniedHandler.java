package com.shery.digiledger.exception;

import java.io.IOException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Custom handler for 403 Forbidden errors thrown by the Spring Security filter chain.
 * This ensures a consistent JSON error structure for authorization failures.
 */
@Component
public class DelegatingAccessDeniedHandler implements AccessDeniedHandler {

    // Inject the MVC resolver to process the exception
    private final HandlerExceptionResolver resolver;

    public DelegatingAccessDeniedHandler(HandlerExceptionResolver handlerExceptionResolver) {
        this.resolver = handlerExceptionResolver;
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {

        // 1. Set the exception on the request
        request.setAttribute("jakarta.servlet.error.exception", accessDeniedException);
        request.setAttribute("jakarta.servlet.error.status_code", HttpServletResponse.SC_FORBIDDEN);
        
        // 2. Delegate the error processing to Spring MVC (the @RestControllerAdvice)
        resolver.resolveException(request, response, null, accessDeniedException);
    }
}