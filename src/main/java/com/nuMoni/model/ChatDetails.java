package com.nuMoni.model;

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
@Document(collection = "chat_details")
public class ChatDetails {

    @Id
    private String id;

    private String senderId; // auth userId ( customer or merchant)

    private String receiverId; // auth userId ( customer or merchant)

    private String sendBy;  // Customer , Merchant

    private String customerId;

    private String merchantId;

    private String text;  // message

    private String createdBy;

    private boolean read;

    private boolean mechantchat;
    private boolean customerchat;

    private boolean delivery;

    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;
}
