package com.nuMoni.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
@Getter
@Setter
@NoArgsConstructor
@Document(collection = "bankInformation")
public class BankInformation {


    @Id
    private String id;

    private String merchantId;

    private String bankname;

    private String bankcode;

    private String accountNo;

    private String accountHolderName;

    private String bankTransferCode;
    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;
}
