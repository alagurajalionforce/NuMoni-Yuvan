package com.nuMoni.dto;

import com.nuMoni.model.DealImage;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class DealImageDTO {

    private String id;

    private String dealId;

    private String imagePath;

    public DealImageDTO(DealImage dealImage) {
        this.id = dealImage.getId();
        this.dealId = dealImage.getId();
        this.imagePath = dealImage.getImagePath();
    }
}
