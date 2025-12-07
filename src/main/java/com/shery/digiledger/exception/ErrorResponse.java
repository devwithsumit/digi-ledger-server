package com.shery.digiledger.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@Builder
public class ErrorResponse {
	
	@Default
    private LocalDateTime timestamp = LocalDateTime.now();
    private String message;
    private String error;
    private Integer status;

    public ErrorResponse(String message, String error, HttpStatus status) {
        this.timestamp = LocalDateTime.now();
        this.message = message;
        this.error = error;
        this.status = status.value();
    }
}