package com.nuMoni.payload.request;

import java.util.List;
import java.util.Set;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
 
@Getter
@Setter
@NoArgsConstructor
public class SignupRequest {


    @NotBlank
    @Size(min = 3, max = 50)
    private String username; // email
 
   
    private Set<String> roles;
    
    @NotBlank
    @Size(min = 6, max = 50)
    private String password;

    
    @NotBlank
    @Size(min = 7, max = 20)
    private String phoneNumber;

    @NotBlank
    @Size(min = 3, max = 50)
    private String name;

    private Boolean termAndCondition;

    private Boolean registeredBusiness;

    @NotBlank
    @Size(min = 3, max = 120)
    private String businessName;

    private String businessImagePath;

    private String businessPhoneNo;

    private String businessEmail;

    private String storeNo;

    private String tin;

    private List<String> category;

    private String description;

    private String street;

    private String city;

    private String country;

    private String latitude;

    private String longitude;

    private String website;

    private String whatsapp;

    private String facebook;

    private String instagram;

    private String twitter;

    private String linkedin;

    private String snapchat;

    private String tiktok;

    private String deviceId;

    private String idCardNo;
    private String nationalIdCardNo;
    private String businessReqNo;
    private String spendMinimumAmount;
    private Boolean sellOffline  ;

    private Boolean verifiedNin ;
    private Boolean verifiedTin ;
    private Boolean verifiedCac;

    private String cacDocumentPath;
    private String reqCertificatePath;
    private String tinNo;
    private String tinPath;
    private String menuPath;

    private String bankname;
    private String bankcode;
    private String bankTransferCode;
    private String accountHolderName ;
    private String accountNo;
    private String bvn;


}
