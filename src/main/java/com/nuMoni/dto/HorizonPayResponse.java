package com.nuMoni.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HorizonPayResponse {
    public String msg;
    public int code;
    public HorizonPayResponseData data;
}
