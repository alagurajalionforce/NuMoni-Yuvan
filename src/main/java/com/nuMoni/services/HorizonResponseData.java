package com.nuMoni.services;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Setter
@Getter
@NoArgsConstructor
public class HorizonResponseData {

    public String code;
    public String msg;
    public Map<String, String> data;
}
