package com.nuMoni.payload.response;

import lombok.Getter;
import lombok.Setter;



@Getter
@Setter
public class CustomerPaymentResponse {
    private String merchantId;
    private String merchantName;
    private Double percentage;
    private Double rewardPoints;
    private String amount;
    private boolean status;
    private String token;

}
