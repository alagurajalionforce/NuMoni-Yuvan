package com.nuMoni.dto;

import com.nuMoni.model.MerchantDetails;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.Date;
import java.util.List;
@Getter
@Setter
@NoArgsConstructor
public class MerchantDTO {


    private String id;
    private String email;
    private String businessImagePath;
    private String businessPhoneNo;
    private String businessName;
    private Boolean termAndCondition;
    private Boolean registeredBusiness;
    private String tin;
    private List<String> category;
    private String userId;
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
    private Date createdDt;
    private Date updatedDt;
    private String rewardNumber;
    private String paymentStatus;
    private boolean notification;
    private String qrCode;
    private Boolean sellOffline;
    private Boolean verifiedNin;
    private Boolean verifiedTin;
    private Boolean verifiedCac;
    private String status;
    public MerchantDTO(MerchantDetails merchantDetails) {
        this.id = merchantDetails.getId();
        this.email = merchantDetails.getEmail();
        this.businessImagePath = merchantDetails.getBusinessImagePath();
        this.businessPhoneNo = merchantDetails.getBusinessPhoneNo();
        this.businessName = merchantDetails.getBusinessName();
        this.termAndCondition = merchantDetails.getTermAndCondition();
        this.registeredBusiness = merchantDetails.getRegisteredBusiness();
        this.tin = merchantDetails.getTin();
        this.category = merchantDetails.getCategory();
        this.userId = merchantDetails.getUserId();
        this.storeNo = merchantDetails.getStoreNo();
        this.description = merchantDetails.getDescription();
        this.website = merchantDetails.getWebsite();
        this.whatsapp = merchantDetails.getWhatsapp();
        this.facebook = merchantDetails.getFacebook();
        this.instagram = merchantDetails.getInstagram();
        this.twitter = merchantDetails.getTwitter();
        this.linkedin = merchantDetails.getLinkedin();
        this.snapchat = merchantDetails.getSnapchat();
        this.tiktok = merchantDetails.getTiktok();
        this.deviceId = merchantDetails.getDeviceId();
        this.idCardNo = merchantDetails.getIdCardNo();
        this.nationalIdCardNo = merchantDetails.getNationalIdCardNo();
        this.businessReqNo = merchantDetails.getBusinessReqNo();
        this.spendMinimumAmount = merchantDetails.getSpendMinimumAmount();
        this.cacDocumentPath = merchantDetails.getCacDocumentPath();
        this.reqCertificatePath = merchantDetails.getReqCertificatePath();
        this.tinNo = merchantDetails.getTinNo();
        this.tinPath = merchantDetails.getTinPath();
        this.menuPath = merchantDetails.getMenuPath();
        //this.bankname = merchantDetails.getBankname();
        //this.accountNo = merchantDetails.getAccountNo();
        this.createdDt = merchantDetails.getCreatedDt();
        this.updatedDt = merchantDetails.getUpdatedDt();
        this.rewardNumber = merchantDetails.getRewardNumber();
        this.paymentStatus = merchantDetails.getPaymentStatus();
        this.notification = merchantDetails.getRegisteredBusiness();
        this.qrCode = merchantDetails.getQrCode();
        this.sellOffline = merchantDetails.getSellOffline();
        this.verifiedNin = merchantDetails.getVerifiedNin();
        this.verifiedTin = merchantDetails.getVerifiedTin();
        this.verifiedCac = merchantDetails.getVerifiedCac();
        this.status = merchantDetails.getStatus();
    }
}
