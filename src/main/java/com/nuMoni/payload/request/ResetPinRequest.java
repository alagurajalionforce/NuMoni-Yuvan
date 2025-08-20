package com.nuMoni.payload.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPinRequest {
	private String oldpin;
	
	private String newpin;

	
}
