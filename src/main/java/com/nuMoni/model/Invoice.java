package com.nuMoni.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@Document(collection = "invoice")
public class Invoice {

    @Id
    private String id;

    private String userId;  // createBy

    private String invoiceNo;

    private String dealId;

    private String merchantUserId;

    private String merchantId;

    private String customerUserId;

    private String customerId;

    private double invoiceAmount;

    private double tipAmount;

    private double totalAmount;

    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;


}
