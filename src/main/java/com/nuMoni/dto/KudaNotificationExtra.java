package com.nuMoni.dto;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class KudaNotificationExtra {

    private String beneficiaryBankCode;
    private String beneficiaryBankName;
    private String beneficiaryName;
    private String beneficiaryAccount;
    private String service;
    private String subService;
    private String others;
}
