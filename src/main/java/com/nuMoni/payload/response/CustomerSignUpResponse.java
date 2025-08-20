package com.nuMoni.payload.response;

import com.nuMoni.model.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSignUpResponse {
	private String id;
	private String username;
	private String phoneNumber;
	private List<Role> roles;
}
