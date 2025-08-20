package com.nuMoni.payload.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReferRequest {

    private String customerId;
    private String phoneNo;
    private String text;

}