package com.shery.digiledger.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;

@Configuration
// @EnableEncryptableProperties
public class AppConfig {

	@Bean
	ModelMapper modelMapper() {
		return new ModelMapper();
	}

	// @Bean
	// CommonsRequestLoggingFilter requestLoggingFilter() {
	// CommonsRequestLoggingFilter loggingFilter = new
	// CommonsRequestLoggingFilter();
	// loggingFilter.setIncludeClientInfo(true);
	// loggingFilter.setIncludeQueryString(true);
	// loggingFilter.setIncludePayload(true); // Caution: logs request body
	// (sensitive data)
	// loggingFilter.setMaxPayloadLength(1000);
	// loggingFilter.setIncludeHeaders(false);
	// // Define messages that wrap the log content
	// loggingFilter.setAfterMessagePrefix("AFTER REQUEST: ");
	// loggingFilter.setBeforeMessagePrefix("BEFORE REQUEST: ");
	// return loggingFilter;
	// }
}
