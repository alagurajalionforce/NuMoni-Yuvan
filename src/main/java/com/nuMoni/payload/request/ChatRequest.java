package com.nuMoni.payload.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ChatRequest {

    private String senderId; // auth userId ( customer or merchant)

    private String receiverId; // auth userId ( customer or merchant)

    private String sendBy;  // Customer , Merchant

    private String text;
}
