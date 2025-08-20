package com.nuMoni.model;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "deals")
public class Deals {


    @Id
    private String id;

    private String userId;

    private String name;


    //private List<DealImage> imagePath;

    private String description;

    private String dealType;

    private String initialPrice;

    private String discount;

    private String newPrice;

    private String category;

    private Date startDate;

    private Date endDate;

    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;
}
