package com.nuMoni.utils;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class UserThreadDetails implements Serializable {

    private String deviceId;

    public Map<String,String> bankInformation;

    public Map<String, String> getBankInformation() {
        if (bankInformation == null) {
            bankInformation = new HashMap<String, String>();
        }
        return bankInformation;
    }

    public void setBankInformation(Map<String, String> bankInformation) {
        this.bankInformation = bankInformation;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceId() {
        return deviceId;
    }
}
