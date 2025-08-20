package com.nuMoni.payload.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BankRequest {

    private String id; // bankinformationId
    private String merchantId;
    private String bankname;
    private String bankcode;
    private String bankTransferCode;
    private String accountNo;
    private String accountHolderName;
}
