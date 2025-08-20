package com.nuMoni.model;

import com.nuMoni.payload.request.CreateFavouriteRequest;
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
@Document(collection = "customer_favourite")
public class CustomerFavourite {

    @Id
    private String id;

    private String dealId;

    private String customerId;

    private String category;

    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;


    public CustomerFavourite(CreateFavouriteRequest favouriteRequest) {
        this.id = favouriteRequest.getId();
        this.dealId = favouriteRequest.getDealId();
        this.customerId = favouriteRequest.getCustomerId();
        this.category = favouriteRequest.getCategory();
    }
}
