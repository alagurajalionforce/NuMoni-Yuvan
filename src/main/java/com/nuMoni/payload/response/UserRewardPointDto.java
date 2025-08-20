package com.nuMoni.payload.response;

import java.time.Instant;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRewardPointDto {

	private String userId;

	private String userName;
	
	private String firstName;


	private String fullName;

	private String phoneNumber;
	
	private String lastName;


	private String totalPoints;
	
	private String rewardId;

	private String status;
	
	private String userImage;

}
