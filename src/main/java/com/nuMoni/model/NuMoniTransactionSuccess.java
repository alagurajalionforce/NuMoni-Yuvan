package com.nuMoni.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Setter
@Getter
@Document(collection = "transaction_success")
public class NuMoniTransactionSuccess {

    @Id
    private String id; // (primary)

    private String ledgerId;

    private String merchantId;

    private String customerId;

    private String ledgerType;

    private String type;

    private String transactionNo;    // (paymentGate refno OR local NumoniTranctionNo)

    private String transactionId;   // (paymentGate refId OR local NumoniTranctionNID)

    private String trn_type;  // credit = C or debit = D

    private Double trn_in_amount;  // (credit amount)

    private Double fee;  // (horizon pay fee)

    private Double trn_out_amount; // (debit amount)

    private Double balance_amount;   // (available amount)



    private String status;

    private Date createdDt;

    public NuMoniTransactionSuccess(CustomerWalletLedger customerWalletLedger) {
        this.id = customerWalletLedger.getId();
        this.ledgerId = customerWalletLedger.getId();
        this.merchantId = customerWalletLedger.getMerchantId();
        this.customerId = customerWalletLedger.getCustomerId();
        this.ledgerType = "Customer";
        this.type = customerWalletLedger.getType();
        this.transactionNo = customerWalletLedger.getTransactionNo();
        this.transactionId = customerWalletLedger.getTransactionId();
        this.trn_type = customerWalletLedger.getTrn_type();
        this.fee = customerWalletLedger.getFee();
        this.trn_in_amount = customerWalletLedger.getTrn_in_amount();
        this.trn_out_amount = customerWalletLedger.getTrn_out_amount();
        this.balance_amount = customerWalletLedger.getBalance_amount();
    }

    public NuMoniTransactionSuccess(MerchantWalletLedger customerWalletLedger) {
        this.id = customerWalletLedger.getId();
        this.ledgerId = customerWalletLedger.getId();
        this.merchantId = customerWalletLedger.getMerchantId();
        this.customerId = customerWalletLedger.getCustomerId();
        this.ledgerType = "Merchant";
        this.type = customerWalletLedger.getType();
        this.transactionNo = customerWalletLedger.getTransactionNo();
        this.transactionId = customerWalletLedger.getTransactionId();
        this.fee = customerWalletLedger.getFee();
        this.trn_type = customerWalletLedger.getTrn_type();
        this.trn_in_amount = customerWalletLedger.getTrn_in_amount();
        this.trn_out_amount = customerWalletLedger.getTrn_out_amount();
        this.balance_amount = customerWalletLedger.getBalance_amount();
    }
}
