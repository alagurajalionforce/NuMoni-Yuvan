package com.nuMoni.model;


import java.util.Date;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document(collection = "reviews")
@Getter
@Setter
public class Review {

    @Id
    private String id;

    private String merchantId;

    private String customerId;

    private int rating;

    private String comment;

    //@CreatedDate
	private Date createdDt;

	//@LastModifiedDate
	private Date updatedDt;
}

