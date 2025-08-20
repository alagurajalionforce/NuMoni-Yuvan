package com.nuMoni.payload.response;

import com.nuMoni.model.CustomerAddMoney;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AddMoneyResponse {

    private String id;

    private String userId; // auth user Id

    private String customerId; // customer Id

    private Double transactionAmount;
    private boolean status;

    public AddMoneyResponse(CustomerAddMoney addMoney) {
        this.id = addMoney.getId();
        this.userId = addMoney.getUserId();
        this.customerId = addMoney.getCustomerId();
        this.transactionAmount = addMoney.getTransactionAmount();
    }

}
