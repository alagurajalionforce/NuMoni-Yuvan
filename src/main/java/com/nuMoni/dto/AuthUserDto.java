package com.nuMoni.dto;

import com.nuMoni.model.User;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AuthUserDto {


    private String id;

    private String email;

    private String userType;

    private String phoneNumber;

    private String name;


    public AuthUserDto(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.userType = user.getUserType();
        this.phoneNumber = user.getPhoneNumber();
        this.name = user.getName();
    }
}
