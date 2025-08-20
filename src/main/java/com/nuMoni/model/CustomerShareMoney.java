package com.nuMoni.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "customer_share_money")
public class CustomerShareMoney {


    @Id
    private String id;

    private String userId; // auth user Id

    private String sentUserId;  // auth userId

    private String sentCustomerId;  // customerId

    private String receiveUserId; // auth userId

    private String receiveCustomerId; // customerId

    private Double transactionAmount;

    //@LastModifiedDate
    private Date updatedDt;
}
