package com.nuMoni.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "customerDetails")
public class CustomerDetails {


    @Id
    private String id;


    @NotBlank
    private String name;

    @NotBlank
    private String email;

    @NotBlank
    @Size(max = 50)
    private Boolean termAndCondition;

    private String userId;

    private String phoneNumber;

    private String qrCode;

    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;


    @Field
    protected String kudaAccountNumber;

    @Field
    protected String kudaAccountHolderName;

    // notification yes / no

    private boolean notification;




}
