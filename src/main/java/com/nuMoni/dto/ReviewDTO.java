package com.nuMoni.dto;

import com.nuMoni.model.Review;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@NoArgsConstructor
public class ReviewDTO {

    private String id;

    private String merchantId;

    private String customerId;

    private String customerName;

    private int rating;

    private String comment;

    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;


    public ReviewDTO(Review review) {
        this.id = review.getId();
        this.merchantId = review.getMerchantId();
        this.customerId = review.getCustomerId();
        this.customerName = review.getCustomerId();
        this.rating = review.getRating();
        this.comment = review.getComment();
        this.createdDt = review.getCreatedDt();
        this.updatedDt = review.getUpdatedDt();
    }
}
