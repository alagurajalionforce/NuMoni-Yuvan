package com.nuMoni.model;

import com.nuMoni.payload.request.ChatConfigRequest;
import com.nuMoni.utils.DateUtill;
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
@Document(collection = "chat_config")
public class ChatConfiguration {


    @Id
    private String id;

    private String userId;  // auth userId ( merchant user only )

    private String merchantId;

    private String merchantName;

    private Long noOfDays;

    private Date fromDate;  // message

    private Date toDate;   // toDate

    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;

    public ChatConfiguration(ChatConfigRequest chatConfigRequest) {
        DateUtill dateUtill = new DateUtill();
        this.id = chatConfigRequest.getUserId();
        this.userId = chatConfigRequest.getUserId();
        this.noOfDays = chatConfigRequest.getNoOfDays();
        this.merchantName = chatConfigRequest.getMerchantName();
        this.merchantId = chatConfigRequest.getMerchantId();
        this.fromDate = dateUtill.getStringTODateWk(chatConfigRequest.getFromDate());
        this.toDate = dateUtill.getStringTODateWk(chatConfigRequest.getToDate());

    }
}
