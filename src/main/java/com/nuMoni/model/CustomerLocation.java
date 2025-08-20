package com.nuMoni.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "customerlocation")
public class CustomerLocation {


    @Id
    private String id;

    private String customerId;

    private String homeNumber;

    private String street;

    private String city;

    private String country;

    private String latitude;

    private String longitude;

    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;

}
