package com.nuMoni.payload.request;

import com.nuMoni.model.DealImage;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class DealRequest {

    private String id;

    private String name;

    private List<DealImage> imagePath;

    private String description;

    private String dealType;

    private String initialPrice;

    private String discount;

    private String newPrice;

    private String category;

    private String startDate;

    private String endDate;

}
