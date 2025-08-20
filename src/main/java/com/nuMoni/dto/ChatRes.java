package com.nuMoni.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChatRes {

    private String merchantId;
    private String customerId;
    private String customerName;
    private Date lastUpdated;

    //chant DEtails Res
    private String id;

    private String merchantName;
    private String merchantImagePath;
    private String sendBy;  // Customer , Merchant
    private boolean read;
    private boolean delivery;

    private String text;  // message

    private Date createdDt;

}
