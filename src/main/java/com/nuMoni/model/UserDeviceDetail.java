package com.nuMoni.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "userDeviceDetail")
@Getter
@Setter
public class UserDeviceDetail {

    @Id
    private String id;

    private String userId;

    private String deviceId;

    @CreatedDate
	private Date createdDt;

	@LastModifiedDate
	private Date updatedDt;
}

