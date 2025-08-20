package com.nuMoni.payload.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PasswordRequest {

    public String oldPassword;
    public String newPassword;
    public String userType;

}
