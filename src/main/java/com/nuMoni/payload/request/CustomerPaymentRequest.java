package com.nuMoni.payload.request;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class CustomerPaymentRequest {
    private String merchantId;
    private String amount;
    private String phoneNumber;
	
}
