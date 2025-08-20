package com.nuMoni.payload.request;

import com.nuMoni.model.ChatConfiguration;
import com.nuMoni.utils.DateUtill;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
public class ChatConfigRequest {

    private String id;
    private String userId;
    private String merchantId;
    private String merchantName;
    private Long noOfDays;

    private String fromDate;

    private String toDate;


    public ChatConfigRequest(ChatConfiguration chatConfigRequest) {
        DateUtill dateUtill = new DateUtill();
        this.id = chatConfigRequest.getId();
        this.userId = chatConfigRequest.getUserId();
        this.noOfDays = chatConfigRequest.getNoOfDays();
        this.merchantName = chatConfigRequest.getMerchantName();
        this.merchantId = chatConfigRequest.getMerchantId();
        this.fromDate = dateUtill.getDateTOStringWk(chatConfigRequest.getFromDate());
        this.toDate = dateUtill.getDateTOStringWk(chatConfigRequest.getToDate());

    }
}
