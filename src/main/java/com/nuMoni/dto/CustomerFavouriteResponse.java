package com.nuMoni.dto;

import com.nuMoni.model.CustomerFavourite;
import com.nuMoni.payload.response.CustomerDealsResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerFavouriteResponse {

    private String id;

    private String dealId;

    private String customerId;

    private String category;


    private Date createdDt;

    private CustomerDealsResponse dealDetails;

    public CustomerFavouriteResponse(CustomerFavourite favourite) {
        this.id = favourite.getId();
        this.dealId = favourite.getDealId();
        this.customerId = favourite.getCustomerId();
        this.category = favourite.getCategory();
    }
}
