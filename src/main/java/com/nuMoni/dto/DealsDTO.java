package com.nuMoni.dto;

import com.nuMoni.model.DealImage;
import com.nuMoni.model.Deals;
import com.nuMoni.utils.DateUtill;
import lombok.Getter;
import lombok.Setter;


import java.util.List;
@Setter
@Getter
public class DealsDTO {

    private String id;

    private String userId;

    private String name;

    private List<DealImageDTO> imagePath;

    private String description;

    private String dealType;

    private String initialPrice;

    private String discount;

    private String newPrice;

    private String category;

    private String startDate;

    private String endDate;



    public DealsDTO(Deals deals) {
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
