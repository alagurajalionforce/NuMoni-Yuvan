package com.nuMoni.model;

import java.util.Date;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document(collection = "businessimage")
@Getter
@Setter
public class BusinessImage {

	
	 	@Id
	    private String id;
	    private String userId;
	    private String image; 
		//@CreatedDate
		private Date createdDt;

		//@LastModifiedDate
		private Date updatedDt;
}
