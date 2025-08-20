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
@Document(collection = "customer_load_money")
public class CustomerAddMoney {

    @Id
    private String id;

    private String userId; // auth user Id

    private String customerId; // customer Id

    private Double transactionAmount;

    private Double bonusAmount;

    private Double totalAmount;

    //@LastModifiedDate
    private Date updatedDt;

}
