package com.nuMoni.payload.request;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {


	@NotBlank
	private String username;

	@NotBlank
	private String password;

	private String deviceId;

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
}
