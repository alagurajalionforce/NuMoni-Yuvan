package com.nuMoni.dto;

import com.nuMoni.model.SupportImage;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SupportImageDTO {

    private String id;

    private String supportId;

    private String imagePath;

    public SupportImageDTO(SupportImage supportImage) {
        this.id = supportImage.getId();
        this.supportId = supportImage.getSupportId();
        this.imagePath = supportImage.getImagePath();
    }
}
