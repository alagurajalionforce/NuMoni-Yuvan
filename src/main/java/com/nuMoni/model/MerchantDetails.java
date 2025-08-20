package com.nuMoni.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "merchantDetails")
public class MerchantDetails {


    @Id
    private String id;

    @NotBlank
    private String email;  //businessEmail


    private String businessImagePath;


    private String businessPhoneNo;

    @NotBlank
    @Size(max = 120)
    private String businessName;

    @NotBlank
    @Size(max = 50)
    private Boolean termAndCondition;

    @NotBlank
    @Size(max = 50)
    private Boolean registeredBusiness;

    @NotBlank
    @Size(max = 24)
    private String tin;

    @NotBlank
    private List<String> category;

    private String userId;

    @NotBlank
    private String storeNo;

    private String description;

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

    private String cacDocumentPath;

    private String reqCertificatePath;

    private String tinNo;

    private String tinPath;

    private String menuPath;

    private String bankname;

    private String accountNo;

    //@CreatedDate
    private Date createdDt;

    //@LastModifiedDate
    private Date updatedDt;

    private String rewardNumber;

    private String paymentStatus;

    // notification yes / no

    private boolean notification;

    private String qrCode;

    private Boolean sellOffline  ;

    private Boolean verifiedNin ;

    private Boolean verifiedTin ;

    private Boolean verifiedCac;

    private String status;

}
