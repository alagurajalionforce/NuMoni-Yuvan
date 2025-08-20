package com.nuMoni.payload.request;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
 
@Getter
@Setter
@NoArgsConstructor
public class BusinessRequest {

    private String merchantId;

    private String businessImagePath;

    private String businessPhoneNo;

    private Boolean registeredBusiness;

    private String businessEmail;

    private String businessName;

    private String description;

    private String idCardNo;

    private String nationalIdCardNo;

    private String businessReqNo;

    private String cacDocumentPath;

    private String reqCertificatePath;

    private String tinNo;

    private String tinPath;

    private String menuPath;

    private String spendMinimumAmount;
}
