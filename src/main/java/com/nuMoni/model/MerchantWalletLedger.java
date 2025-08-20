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
@Document(collection = "merchant_wallet_ledger")
public class MerchantWalletLedger {

    @Id
    private String id; // (primary)

    private String merchantId;  // auth userId

    private String customerId;  // auth userId

    private String invoiceRefId;  // invoiceId

    private String invoiceNo;

    private String type;   // (Sales, ServiceFees)

    private String numoni_transaction_ref_id;   // (local payment Id)

    private String transactionNo;    // (paymentGate refno OR local NumoniTranctionNo)

    private String transactionId;   // (paymentGate refId OR local NumoniTranctionNID)

    private String trn_type;  // credit = C or debit = D

    private Double trn_in_amount;  // (credit amount)

    private Double trn_out_amount; // (debit amount)

    private Double balance_amount;   // (available amount)

    private Double wallet_amount;   // (available amount)

    private String status;


    private Date paymentDt;

    private Date createdDt;

    private Date updatedDt;


    private String rawHorizonSentResponse;

    private Double fee;  // (horizon pay fee)

    private String orderNo;  // horizonPay

    private String rawHorizonReceiveWebHookResponse;
}
