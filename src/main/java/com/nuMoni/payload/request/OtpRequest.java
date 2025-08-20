package com.nuMoni.payload.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OtpRequest {

	private Long otp;
	
	private String userName;

	private String userType;

	
}
