package com.nuMoni.payload.response;

import com.nuMoni.utils.DateUtill;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerTransactionResponse {


    public String customerId;
    public String merchantId;
    public String customerName;
    public String merchantName;
    public String merchantImageURl;
    public String customerImageURl;
    public String createdDt;
    public String type;
    public String transactionId;
    public String status;
    public String trnType;
    public Double amount;

    public String kudaAccountNumber;
    public String bankName;
    public String receiveCustomerId;
    public String receiveCustomerName;
    public String receiveCustomerUserid;
    public String receiveCustomerImageURl;

    public String senderCustomerId;
    public String senderCustomerUserid;
    public String senderCustomerName;
    public String senderCustomerImageURl;

    public CustomerTransactionResponse(MerchantTransaction merchantTransaction) {
        DateUtill dateUtill = new DateUtill();
        this.customerId = merchantTransaction.getCustomerId();
        this.customerName = merchantTransaction.getCustomername();
        this.customerImageURl = merchantTransaction.getCustomerImage();
        this.merchantId = merchantTransaction.getMerchantId();
        this.merchantName = merchantTransaction.getMerchantName();
        this.merchantImageURl = merchantTransaction.getMerchantImage();

        this.receiveCustomerId = merchantTransaction.getReceiveCustomerId();
        this.receiveCustomerName = merchantTransaction.getReceiveCustomerName();
        this.receiveCustomerUserid = merchantTransaction.getReceiveCustomerUserid();
        this.receiveCustomerImageURl = merchantTransaction.getReceiveCustomerImage();

        this.senderCustomerId = merchantTransaction.getSenderCustomerId();
        this.senderCustomerName = merchantTransaction.getSenderCustomerName();
        this.senderCustomerUserid = merchantTransaction.getSenderCustomerUserid();
        this.senderCustomerImageURl = merchantTransaction.getSenderCustomerImage();

        this.status = merchantTransaction.getStatus();

        this.createdDt = dateUtill.getDateTODateTimeStringWk(merchantTransaction.getCreatedDt());
        this.type = merchantTransaction.getType();
        this.transactionId = merchantTransaction.getTransactionId();
        this.trnType = merchantTransaction.getTrnType();

        if(merchantTransaction.getType() !=null && merchantTransaction.getType().equalsIgnoreCase("LOAD_MONEY")){
            this.kudaAccountNumber = merchantTransaction.getKudaAccountNumber();
            this.bankName = "KUDA";
        }

        if (merchantTransaction.getTrnType().equalsIgnoreCase("C")) {
            this.amount = merchantTransaction.getTrnInAmount();
        } else {
            this.amount = merchantTransaction.getTrnOutAmount();
        }

    }
}
