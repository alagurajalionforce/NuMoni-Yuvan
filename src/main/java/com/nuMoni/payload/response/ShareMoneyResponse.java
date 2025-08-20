package com.nuMoni.payload.response;

import com.nuMoni.model.CustomerAddMoney;
import com.nuMoni.model.CustomerShareMoney;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ShareMoneyResponse {

    private String id;

    private String userId; // auth user Id

    private Double transactionAmount;

    private boolean status;

    private String sentUserId;  // auth userId

    private String sentCustomerId;  // customerId

    private String receiveUserId; // auth userId

    private String receiveCustomerId; // customerId

    public ShareMoneyResponse(CustomerShareMoney addMoney) {
        this.id = addMoney.getId();
        this.userId = addMoney.getUserId();
        this.sentCustomerId = addMoney.getSentCustomerId();
        this.sentUserId = addMoney.getSentUserId();
        this.receiveCustomerId = addMoney.getReceiveCustomerId();
        this.receiveUserId = addMoney.getReceiveUserId();
        this.transactionAmount = addMoney.getTransactionAmount();
    }
}
