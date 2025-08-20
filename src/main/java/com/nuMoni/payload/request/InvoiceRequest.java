package com.nuMoni.payload.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvoiceRequest {

    private String dealId;

    private String merchantUserId;

    private String merchantId;

    private String customerUserId;

    private String customerId;

    private double amount;

    private double tipAmount;
}
