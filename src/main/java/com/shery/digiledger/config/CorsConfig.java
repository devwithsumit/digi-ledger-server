package com.shery.digiledger.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    // 1. Inject the comma-separated list of origins from application.properties/env
    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 2. Split the string into an array for use in the registry
        String[] origins = allowedOrigins.split(",");
        System.out.println("Allowed Origins for CORS: " + String.join(", ", origins));

        registry.addMapping("/**") // Apply CORS to all paths
                .allowedOrigins(origins) // Specify allowed origins
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Specify allowed HTTP methods
                .allowedHeaders("*") // Allow all headers
                .allowCredentials(true) // Allow sending credentials like cookies
                .maxAge(3600); // Cache pre-flight request for 1 hour
    }
}
