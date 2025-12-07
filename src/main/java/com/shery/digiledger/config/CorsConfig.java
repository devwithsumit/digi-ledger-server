package com.shery.digiledger.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
public class CorsConfig implements WebMvcConfigurer {

	@Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Apply CORS to all paths
                .allowedOrigins(
//                		"*",
                		"http://localhost:5173",
                		"http://192.168.1.3:5173/",
                		"http://localhost:4173/",
                		"http://192.168.1.3:4173/",
                		"https://your-frontend-domain.com"
                ) // Specify allowed origins
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Specify allowed HTTP methods
                .allowedHeaders("*") // Allow all headers
                .allowCredentials(true) // Allow sending credentials like cookies
                .maxAge(3600); // Cache pre-flight request for 1 hour
    }
}
