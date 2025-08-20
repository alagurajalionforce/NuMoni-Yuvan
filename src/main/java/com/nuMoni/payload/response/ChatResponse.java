package com.nuMoni.payload.response;

import com.nuMoni.dto.ChatRes;
import com.nuMoni.model.ChatDetails;
import com.nuMoni.utils.DateUtill;
import com.nuMoni.utils.S3Utill;
import lombok.Getter;
import lombok.Setter;


import java.util.Date;

@Setter
@Getter
public class ChatResponse {

    private String id;

    private String senderId; // auth userId ( customer or merchant)

    private String customerId;
    private String merchantId;

    private String customerName;
    private String customerImagePath;
    private String merchantName;
    private String merchantImagePath;

    private String receiverId; // auth userId ( customer or merchant)

    private String sendBy;  // Customer , Merchant

    private String text;  // message

    private Date createdDt;

    private Date updatedDt;

    private String lastUpdated;
    private boolean read;
    private boolean delivery;

    public ChatResponse(ChatDetails chat) {
        this.id = chat.getId();
        this.senderId = chat.getSenderId();
        this.receiverId = chat.getReceiverId();
        if (chat.getSendBy().equalsIgnoreCase("Customer")) {
            this.customerId = chat.getSenderId();
            this.merchantId = chat.getReceiverId();
        } else {
            this.merchantId = chat.getSenderId();
            this.customerId = chat.getReceiverId();
        }
        this.sendBy = chat.getSendBy();
        this.text = chat.getText();
        this.createdDt = chat.getCreatedDt();
        this.updatedDt = chat.getUpdatedDt();
    }


    public ChatResponse(ChatRes chat) {

        DateUtill dateUtill = new DateUtill();
        this.senderId = chat.getMerchantId();
        this.receiverId = chat.getCustomerId();
        this.customerId = chat.getCustomerId();
        this.merchantId = chat.getMerchantId();
        this.customerName = chat.getCustomerName();
        this.lastUpdated = dateUtill.getDateTODateTimeStringWk(chat.getLastUpdated());
        if(chat.getSendBy() != null ) {
            this.id = chat.getId();
            if ( chat.getSendBy().equalsIgnoreCase("Customer")) {
                this.senderId = chat.getCustomerId();
                this.receiverId = chat.getMerchantId();
            } else {
                this.senderId = chat.getMerchantId();
                this.receiverId = chat.getCustomerId();
            }
            this.sendBy = chat.getSendBy();
            this.text = chat.getText();
            this.merchantImagePath = chat.getMerchantImagePath();
            this.merchantName = chat.getMerchantName();
            this.read = chat.isRead();
            this.delivery = chat.isDelivery();
        }

    }

    public ChatResponse(CustomerChatRes chat) {
        DateUtill dateUtill = new DateUtill();
        this.senderId = chat.getCustomerId();
        this.receiverId = chat.getMerchantId();
        this.merchantName = chat.getMerchantName();
        this.merchantImagePath = chat.getMerchantImage();
        this.customerName = chat.getCustomerName();
        this.customerImagePath = chat.getCustomerImage();
        this.customerId = chat.getCustomerId();
        this.merchantId = chat.getMerchantId();
        this.text = chat.getText();
        this.lastUpdated = dateUtill.getDateTODateTimeStringWk(chat.getLastUpdated());
    }


}
