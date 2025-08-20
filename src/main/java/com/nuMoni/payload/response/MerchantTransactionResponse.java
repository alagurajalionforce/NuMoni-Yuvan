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
public class MerchantTransactionResponse {


    public String customerId;
    public String merchantId;
    public String merchantName;
    public String merchantImageURl;
    public String customername;
    public String customerImageURl;
    public String createdDt;
    public String type;
    public String transactionId;
    public String status;
    public String trnType;
    public Double amount;

    public MerchantTransactionResponse(MerchantTransaction merchantTransaction) {
        DateUtill dateUtill = new DateUtill();
        this.customerId = merchantTransaction.getCustomerId();
        this.merchantId = merchantTransaction.getMerchantId();
        this.customername = merchantTransaction.getCustomername();
        this.customerImageURl = merchantTransaction.getCustomerImage();
        this.merchantName = merchantTransaction.getMerchantName();
        this.merchantImageURl = merchantTransaction.getMerchantImage();
        this.createdDt = dateUtill.getDateTODateTimeStringWk(merchantTransaction.getCreatedDt());
        this.type = merchantTransaction.getType();
        this.transactionId = merchantTransaction.getTransactionId();
        this.status = merchantTransaction.getStatus();
        this.trnType = merchantTransaction.getTrnType();
        if(merchantTransaction.getTrnType().equalsIgnoreCase("C")) {
            this.amount = merchantTransaction.getTrnInAmount();
        }else {
            this.amount = merchantTransaction.getTrnOutAmount();
        }
    }
}
