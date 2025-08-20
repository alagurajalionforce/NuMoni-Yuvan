package com.nuMoni.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MerchantTransaction {

    public String customerId;
    public String merchantId;
    public String customername;
    public String customerImage;
    public String merchantName;
    public String merchantImage;
    public String customerUserid;
    public String merchantUserid;
    public Date createdDt;
    public String type;
    public String transactionId;
    public String trnType;
    public Double trnInAmount;
    public Double trnOutAmount;
    public Double balanceAmount;

    //accountNO and NAme
    public String kudaAccountNumber;

    public String receiveCustomerId;
    public String receiveCustomerName;
    public String receiveCustomerUserid;
    public String receiveCustomerImage;

    public String senderCustomerId;
    public String senderCustomerUserid;
    public String senderCustomerName;
    public String senderCustomerImage;

    // reconsilation details


    public String status;
    public String invoiceId;
    public String invoiceNo;
    public String dealId;
    public String tipAmt;
    public String invoiceAmount;


}
