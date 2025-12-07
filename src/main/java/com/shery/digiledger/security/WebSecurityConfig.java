package com.shery.digiledger.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.shery.digiledger.config.DelegatingAuthenticationEntryPoint;
import com.shery.digiledger.exception.DelegatingAccessDeniedHandler;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfig {

	
	private final JwtAuthFilter jwtAuthFilter;
	// Inject the new delegating handlers
    private final DelegatingAccessDeniedHandler accessDeniedHandler;
    private final DelegatingAuthenticationEntryPoint authenticationEntryPoint;
	
	@Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
	
	 @Bean
	 SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{

        http
//        	.cors(cors -> cors.configurationSource(corsConfigurationSource()))
        	.csrf(crsfConfig -> crsfConfig.disable())
        	
        	.sessionManagement(sessionConfig -> 
        		sessionConfig.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        	)
        	
        	.authorizeHttpRequests(auth -> auth
        			
        			// 1. Allow all OPTIONS requests for CORS preflight (Crucial for /rooms)
        			.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
        			
        			// 2. Allow the internal Spring Boot error path (for 404 forwarding)
                    .requestMatchers("/error").permitAll() // <--- ADD THIS LINE
                    
                    // 3. Your existing public routes
        			.requestMatchers("/auth/**").permitAll()
        			
        			// 4. Your protected routes (All other requests)
        			.anyRequest().authenticated()
//        			.requestMatchers("/owner/**").hasRole("OWNER")
//        			.requestMatchers("/rooms/**").hasAnyRole("OWNER", "ADMIN")
        	)
        	.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
        	
        	.exceptionHandling(exceptionConfig -> exceptionConfig
        			// 401 UNAUTHORIZED (Authentication failure, e.g., bad/missing token)
        			.authenticationEntryPoint(authenticationEntryPoint) 
        		    // Use the custom handler for 403 FORBIDDEN
        		    .accessDeniedHandler(accessDeniedHandler) 
        	)
        	;
        
//        	.formLogin(Customizer.withDefaults());
        
        return http.build();
    }
	 
	 
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

//	@Bean
	UserDetailsService userDetailsService() {
		
		UserDetails user =
			 User.builder()
				.username("admin")
				.password(passwordEncoder().encode("admin"))
				.roles("ADMIN")
				.build();

		return new InMemoryUserDetailsManager(user);
	}
}
