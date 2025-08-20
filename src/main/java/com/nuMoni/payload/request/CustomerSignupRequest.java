package com.nuMoni.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class CustomerSignupRequest {
/*
    @NotBlank
    @Size(min = 1, max = 50)
    private String firstName;
    
    private String lastName;
    
    
    @NotBlank
    @Size(min = 4, max = 6)
    private String gender;*/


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
    private String name; // fullName


    private Boolean termAndCondition;

    private String deviceId;



    private String homeNumber;

    private String street;

    private String city;

    private String country;

    private String latitude;

    private String longitude;

}
