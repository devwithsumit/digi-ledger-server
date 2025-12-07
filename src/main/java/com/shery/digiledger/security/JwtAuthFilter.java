package com.shery.digiledger.security;

import java.io.IOException;

import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.shery.digiledger.dto.UserDto;
import com.shery.digiledger.model.User;
import com.shery.digiledger.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

	private final AuthUtil authUtil;
	private final UserRepository userRepo;
	private final HandlerExceptionResolver handlerExceptionResolver;
	private final ModelMapper modelMapper;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		try {
			final String requestTokenHeader = request.getHeader("Authorization");

			if (requestTokenHeader == null || !requestTokenHeader.startsWith("Bearer")) {
				filterChain.doFilter(request, response);
				return;
			}

			String token = requestTokenHeader.split("Bearer ")[1];

			String email = authUtil.getEmailFromToken(token);

			// final String ANSI_BLUE = "\u001B[34m";
			final String ANSI_RESET = "\u001B[0m";
			final String ANSI_YELLOW = "\u001B[33m";

			if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

				String jwtLog = String.format("\n%sFetching user by email from token...%s", ANSI_YELLOW, ANSI_RESET);

				System.out.println(jwtLog);
				User user = userRepo.findByEmail(email).orElseThrow();

				UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
						modelMapper.map(user, UserDto.class),
						null,
						user.getAuthorities());
				//
				//
				SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
			}

			filterChain.doFilter(request, response);
		} catch (Exception e) {
			System.out.println("Error in JWT middleware " + e.getMessage());
			handlerExceptionResolver.resolveException(request, response, null, e);

		}
	}

}
