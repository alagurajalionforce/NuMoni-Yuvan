package com.nuMoni.payload.response;

import com.nuMoni.model.CustomerDetails;
import com.nuMoni.model.CustomerLocation;
import com.nuMoni.model.Wallet;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CustomerResponse {


    private String id;

    private String name;

    private String email;

    private Boolean termAndCondition;

    private String userId;

    private Date createdDt;

    private Date updatedDt;

    private String userImagePath;

    private String qrCode;

    private String phoneNumber;

    // notification yes / no

    private boolean notification;

    private List<CustomerLocation> locations;

     private Wallet wallet;


    private String kudaNumber;
    private String kudaAccountHolderName;

    public CustomerResponse(CustomerDetails customerDetails) {
        this.id = customerDetails.getId();
        this.name = customerDetails.getName();
        this.email = customerDetails.getEmail();
        this.qrCode = customerDetails.getQrCode();
        this.phoneNumber = customerDetails.getPhoneNumber();
        this.kudaNumber = customerDetails.getKudaAccountNumber();
        this.kudaAccountHolderName = customerDetails.getKudaAccountHolderName();
        this.termAndCondition = customerDetails.getTermAndCondition();
        this.userId = customerDetails.getUserId();
        this.createdDt = customerDetails.getCreatedDt();
        this.updatedDt = customerDetails.getUpdatedDt();
        this.notification = customerDetails.isNotification();
    }
}
