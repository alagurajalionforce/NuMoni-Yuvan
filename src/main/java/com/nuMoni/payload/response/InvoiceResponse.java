package com.nuMoni.payload.response;

import com.nuMoni.model.Invoice;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceResponse {

    private String id;

    private String invoiceNo;

    private String dealId;

    private String merchantUserId;

    private String merchantName;

    private String merchantId;

    private String customerUserId;

    private String customerId;

    private double invoiceAmount;

    private boolean status;

    public InvoiceResponse(Invoice invoice) {
        this.id = invoice.getId();
        this.invoiceNo = invoice.getInvoiceNo();
        this.dealId = invoice.getDealId();
        this.merchantId = invoice.getMerchantId();
        this.customerUserId = invoice.getCustomerUserId();
        this.customerId = invoice.getCustomerId();
        this.invoiceAmount = invoice.getInvoiceAmount();
        this.merchantUserId = invoice.getMerchantUserId();
        this.merchantName = invoice.getId();
    }
}
