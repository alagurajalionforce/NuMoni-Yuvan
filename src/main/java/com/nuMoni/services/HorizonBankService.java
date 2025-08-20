package com.nuMoni.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.http.exceptions.UnirestException;
import com.nuMoni.dto.HorizonPayBank;
import com.nuMoni.dto.HorizonPayBankResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class HorizonBankService {


    @Value("${partner}")
    private String partner;


   @Autowired
    private PaymentGatewayService paymentGatewayService;


    public Map<String,String> getHorizonPayBankList() {
        Map<String,String> resultMap = new HashMap<>();
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String,String> reqMap = new HashMap<>();
        reqMap.put("partner",partner);
        System.out.println("reqMap" + reqMap);
        String token = paymentGatewayService.getToken();
        try {
            String reqString = objectMapper.writeValueAsString(reqMap);
            System.out.println(reqString);
            Unirest.setTimeouts(0, 0);
            HttpResponse<String> response = Unirest.post("https://smartlink.horizonpayglobal.com/v2/transfer/transcation")
                    .header("Authorization", token)
                    .header("Content-Type", "application/json")
                    .body(reqString)
                    .asString();
            HorizonPayBankResponse stringMap = objectMapper.readValue(response.getBody(), HorizonPayBankResponse.class);
            System.out.println("code  " + stringMap.getCode());
            System.out.println("msg  " + stringMap.getMsg());
            if ((stringMap.getCode() == 200) && (stringMap.getMsg().equalsIgnoreCase("success"))) {
                List<HorizonPayBank> banks = stringMap.getData();
                for(HorizonPayBank bank : banks) {
                    resultMap.put(bank.getName(), bank.getCode());
                }
            }
        } catch (UnirestException | JsonProcessingException e) {
            e.printStackTrace();
        }
        return resultMap;
    }



}
