package com.nuMoni.payload.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ForgetPasswordRequest {



    public String userName;
    public String userType;
    public String password;
}
