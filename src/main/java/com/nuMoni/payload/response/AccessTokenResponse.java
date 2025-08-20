package com.nuMoni.payload.response;

import lombok.Data;

import java.io.Serializable;

/**
 * Object returned on requesting an authentication token from Airtel
 */
@Data
public class AccessTokenResponse implements Serializable {
    private static final long serialVersionUID = 1L;
	private String token_type;
    private String access_token;
    private Long expires_in;
}