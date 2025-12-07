package com.shery.digiledger.dto;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SuccessResponse {
	
	private Integer status;
	private Object data;
	private String message;
}
