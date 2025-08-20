package com.nuMoni.model;

import com.nuMoni.dto.SupportImageDTO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "support_image")
public class SupportImage {

    @Id
    private String id;

    private String supportId;

    private String imagePath;

    public SupportImage(SupportImageDTO supportImage) {
        this.id = supportImage.getId();
        this.supportId = supportImage.getSupportId();
        this.imagePath = supportImage.getImagePath();
    }


}
