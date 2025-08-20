package com.nuMoni.payload.response;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class JwtResponse {

	private String token;
	private String type = "Bearer";
	private String id;
	private String username;
	private String usertype;
	private String refreshToken;
	//private String refreshTokenExpiry;
	private List<String> roles;

	public JwtResponse(String accessToken, String id, String username, String usertype, List<String> roles, String refreshToken) {
		this.token = accessToken;
		this.id = id;
		this.username = username;
		this.usertype = usertype;
		this.roles = roles;
		this.refreshToken=refreshToken;
		//this.refreshTokenExpiry=refreshTokenExpiry;
	}

	
}
