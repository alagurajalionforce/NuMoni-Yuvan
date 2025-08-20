package com.nuMoni.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document(collection = "usermenu")
@Getter
@Setter
public class UserMenu {

	
	 	@Id
	    private String id;
	    private String userId;
	    private String menufile; 
	    private List<String> menuFilesInJpg;

		//@CreatedDate
		private Date createdDt;

		//@LastModifiedDate
		private Date updatedDt;
}
