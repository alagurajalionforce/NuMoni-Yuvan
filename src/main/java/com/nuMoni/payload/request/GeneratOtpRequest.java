package com.nuMoni.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GeneratOtpRequest {
	
	@NotBlank
	private String userName;

	@NotBlank
	public String userType;


	private String phoneNumber;

	
}
