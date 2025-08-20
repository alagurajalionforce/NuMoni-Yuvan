package com.nuMoni.model;

import com.nuMoni.dto.KudaNotificationDTO;
import com.nuMoni.dto.KudaNotificationExtra;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "kuda_notification")
public class KudaNotification {

    @Id
    private String id;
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

    private String rawKudaNotification;


    public KudaNotification(KudaNotificationDTO kudaNotification) {
        this.orderNo = kudaNotification.getOrderNo();
        this.orderStatus = kudaNotification.getOrderStatus();
        this.orderMsg = kudaNotification.getOrderMsg();
        this.orderTypeId = kudaNotification.getOrderTypeId();
        this.transName = kudaNotification.getTransName();
        this.userName = kudaNotification.getUserName();
        this.createAt = kudaNotification.getCreateAt();
        this.sentAt = kudaNotification.getSentAt();
        this.updatedAt = kudaNotification.getUpdatedAt();
        this.origAmt = kudaNotification.getOrigAmt();
        this.transAmt = kudaNotification.getTransAmt();
        this.fee = kudaNotification.getFee();
        this.destAcct = kudaNotification.getDestAcct();
        this.agentAmt = kudaNotification.getAgentAmt();
        this.aggregatorAmt = kudaNotification.getAggregatorAmt();
        this.superAggregatorAmt = kudaNotification.getSuperAggregatorAmt();
        this.rrn = kudaNotification.getRrn();
        this.serialNum = kudaNotification.getSerialNum();
        this.tid = kudaNotification.getTid();
        this.walletId = kudaNotification.getWalletId();
        this.event = kudaNotification.getEvent();
        this.responseCode = kudaNotification.getResponseCode();
        this.commission = kudaNotification.getCommission();
        this.clientOrderNo = kudaNotification.getClientOrderNo();
        this.extra = kudaNotification.getExtra();

    }
}
