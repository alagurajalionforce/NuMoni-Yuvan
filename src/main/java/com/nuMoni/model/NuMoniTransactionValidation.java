package com.nuMoni.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.sql.Time;
import java.time.LocalTime;
import java.util.Date;

@Setter
@Getter
@Document(collection = "transaction_verification")
public class NuMoniTransactionValidation {


    @Id
    private String id;

    private Date createdAt;

    private Date date;

    private LocalTime time;

    private Double totalTopUp;

    private Double totalBonus;

    private Double totalPayOut;

    private Double totalServiceFee;

    private Double walletBankBalance;

    private Double actualBalance;  // (totalTopUp + serviceFee ) - (payOut)   -

    private String status;

}
