package com.nuMoni.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;


@Setter
@Getter
@Document(collection = "notifications")
public class Notification {

    @Id
    private String id;

    private String title;

    private String description;

    private String userId;

    private boolean read;

    //@CreatedDate
	private Date createdDt;

	@LastModifiedDate
	private Date updatedDt;


}

