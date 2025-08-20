package com.nuMoni.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerChatRes {

    private String customerId;
    private String merchantId;
    private String merchantName;
    private String merchantImage;
    private String customerName;
    private String customerImage;
    private String text;
    private Date lastUpdated;
}
