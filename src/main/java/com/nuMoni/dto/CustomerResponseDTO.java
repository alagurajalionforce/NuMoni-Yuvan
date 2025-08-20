package com.nuMoni.dto;

import com.nuMoni.model.CustomerDetails;
import com.nuMoni.payload.response.CustomerResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;


@Getter
@Setter
@NoArgsConstructor
public class CustomerResponseDTO {


    private String id;

    private String name;

    private String email;

    private String userId;

    private Date createdDt;

    private String userImagePath;

    private String phoneNumber;

    public CustomerResponseDTO(CustomerResponse customerDetails) {
        this.id = customerDetails.getId();
        this.name = customerDetails.getName();
        this.email = customerDetails.getEmail();
        this.phoneNumber = customerDetails.getPhoneNumber();
        this.userImagePath = customerDetails.getUserImagePath();
        this.userId = customerDetails.getUserId();
        this.createdDt = customerDetails.getCreatedDt();
    }
}
