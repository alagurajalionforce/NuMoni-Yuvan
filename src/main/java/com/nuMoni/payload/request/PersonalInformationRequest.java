package com.nuMoni.payload.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PersonalInformationRequest {

    private String name;
    private String phoneNumber;
    private String email;


    private String firstName;
    private String lastName;
}
