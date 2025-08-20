package com.nuMoni.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "customer_refer")
public class CustomerRefer {

    @Id
    private String id;

    @NotBlank
    private String userName;

    private String userId;

    @NotBlank
    private String smsText;

    @NotBlank
    private String phoneNumber;


    private Date createdAt;
}
