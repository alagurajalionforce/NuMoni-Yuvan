package com.nuMoni.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@Document(collection = "wallet")
public class Wallet {

    @Id
    private String userId;   // customerId OR merchantId

    private Double amount;  // balance

    //@LastModifiedDate
    private Date createdDt;
}
