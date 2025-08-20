package com.nuMoni.dto;

import lombok.*;

@Setter
@Getter
@NoArgsConstructor
public class KudaNotificationDTO {

    private String orderNo;
    private String orderStatus;
    private String orderMsg;
    private String orderTypeId;
    private String transName;
    private String userName;
    private String createAt;
    private String sentAt;
    private String updatedAt;
    private String origAmt;
    private String transAmt;
    private String fee;
    private String destAcct;
    private String agentAmt;
    private String aggregatorAmt;
    private String superAggregatorAmt;
    private String rrn;
    private String serialNum;
    private String tid;
    private String walletId;
    private String event;
    private String responseCode;
    private String commission;
    private String clientOrderNo;

    private KudaNotificationExtra extra;

}
