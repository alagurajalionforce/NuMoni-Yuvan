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
@Document(collection = "merchant_payment_details")
public class PaymentDetails {

    @Id
    private String id;

    private String invoiceRefId;

    private String invoiceNo;

    private String merchantId;

    private Double invoiceAmount;

    private Double transferAmount;

    private Double transactionFees; // application charge 10 %

    private Double transactionFeesPercentage; // application charge 10 %

    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;
}
