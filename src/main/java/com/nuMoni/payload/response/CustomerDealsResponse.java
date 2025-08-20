package com.nuMoni.payload.response;

import com.nuMoni.dto.DealImageDTO;
import com.nuMoni.model.DealImage;
import com.nuMoni.model.Deals;
import com.nuMoni.model.MerchantLocation;
import com.nuMoni.utils.DateUtill;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class CustomerDealsResponse {

    private String id;

    private String userId;
    private String merchantId;
    private String merchantName;
    private String merchantBusinessImagePath;
    private Boolean registeredBusiness;
    //private String businessReqNo;
    private String spendMinimumAmount;
    private String name;

    private List<DealImageDTO> imagePath;

    private List<MerchantLocation> merchantLocations;

    private String description;

    private String dealType;

    private String initialPrice;

    private String discount;

    private String newPrice;

    private String category;

    private String startDate;

    private String endDate;

    private Boolean customerFavourite = false;

    public CustomerDealsResponse(Deals deals) {
        DateUtill dateUtill = new DateUtill();
        this.id = deals.getId();
        this.userId = deals.getUserId();
        this.name = deals.getName();
        this.description = deals.getDescription();
        this.dealType = deals.getDealType();
        this.initialPrice = deals.getInitialPrice();
        this.discount = deals.getDiscount();
        this.newPrice = deals.getNewPrice();
        this.category = deals.getCategory();
        this.startDate = dateUtill.getDateTOStringWk(deals.getStartDate());
        this.endDate = dateUtill.getDateTOStringWk(deals.getEndDate());
    }
}
