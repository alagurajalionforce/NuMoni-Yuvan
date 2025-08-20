package com.nuMoni.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "customer_wallet_ledger")
public class CustomerWalletLedger {

    @Id
    private String id;

    private String userId;  // auth userId

    private String customerId;  // customerId  Or SenduserId update on sharemoneydebit

    private String merchantId;  // merchantId

    private String receiveCustomerId;  // customerId  Or receiveuserId

    private String senderCustomerId;  // senderCustomerId  update on sharemoneycredit user only

    private String type;   // (AddMoney , Bonus , ShareMoney , Purchase)

    private String transactionNo;    //(paymentGate refno OR local NumoniTranctionNo)

    private String numoni_transaction_ref_id;   // (local numoni addmoney or share money table Id)

    private String transactionId;   //(paymentGate refId OR local NumoniTranctionNID)

    private String trn_type;  // credit = C or debit = D

    private String status;

    private Double fee;  //(horizon pay fee)

    private Double trn_in_amount;  //(credit amount)

    private Double trn_out_amount; //(debit amount)

    private Double balance_amount;   //(available amount)

    private Double wallet_amount;   // (available amount)

    private Date createdDt;   //(dateTime )

    private Date updatedDt;  //(dateTime )


}
