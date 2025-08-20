package com.nuMoni.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HorizonPayBankResponse {

    public String msg;
    public int code;
    public List<HorizonPayBank> data;
}
