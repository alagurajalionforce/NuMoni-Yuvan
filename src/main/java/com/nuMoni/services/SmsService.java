package com.nuMoni.services;

import java.util.*;

import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.Unirest;
import com.nuMoni.dao.CustomerReferRepository;
import com.nuMoni.dao.OtpRepository;
import com.nuMoni.model.CustomerRefer;
import com.nuMoni.model.Otp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;

@Service
public class SmsService {


    @Value("${sms.token}")
    private String token;

    @Value("${sms.baseUrl}")
    private String baseUrl;

    @Value("${sms.type}")
    private String smsType;

    @Value("${sms.senderId}")
    private String smsSenderId;

    @Value("${sms.channel}")
    private String channel;

    @Value("${sms.sendSmsApi}")
    private String smsApi;

    @Value("${sms.countryCode}")
    private String countryCode;


    @Autowired
    OtpRepository otpRepository;

    @Autowired
    CustomerReferRepository customerReferRepository;

    @Autowired
    private RestTemplate restTemplate;

    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);

    private static final int MAX_ATTEMPTS = 3;

    public boolean validateOtp(Long Otp, String userName) {

        Optional<Otp> findbyuser = otpRepository.findByUserName(userName);

        if (findbyuser.isPresent()) {
            Long otpincache = findbyuser.get().getOtp();
            Long expiry = findbyuser.get().getExpiryTime();

            if (expiry > System.currentTimeMillis()) {
                logger.info("Comparing OTPs: cache OTP: {}, request OTP: {}", otpincache, Otp);

                if (otpincache.equals(Otp)) {
                    return true;

                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
        return false;
    }


    public boolean sendExternalRequest(String number, Long Otp, String userName) {

        SmsPayload payload = new SmsPayload();

        String phoneNumber = countryCode + number;
        payload.setTo(phoneNumber);
        payload.setFrom(smsSenderId);
        payload.setType(smsType);
        payload.setChannel(channel);
        payload.setApi_key(token);
        payload.setSms("Dear customer, use this One Time Password " + Otp
                + " to log in to your NuMoni account. This OTP will be valid for the next 5 mins.");
        logger.info(userName);
        String url = baseUrl + smsApi;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<SmsPayload> request = new HttpEntity<>(payload, headers);
        String jsonPayload = null;
        ObjectMapper mapper = new ObjectMapper();
        try {
            jsonPayload = mapper.writeValueAsString(request.getBody());
            logger.info("Request Body: " + jsonPayload);
        } catch (Exception e) {
            e.printStackTrace();
        }

        for (int attempts = 0; attempts < MAX_ATTEMPTS; attempts++) {
            try {


                Unirest.setTimeouts(0, 0);
                HttpResponse<String> response = Unirest.post(url)
                        .header("Content-Type", "application/json")
                        .body(jsonPayload)
                        .asString();

                logger.info("Response ::: " + response.getBody());
                Map<String, String> responseMap = new HashMap<>();
                try {
                    responseMap = mapper.readValue(response.getBody(), HashMap.class);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                logger.info("responseMap ::: " + responseMap);

                // Validate response
                if (responseMap.containsKey("code")) {

                    if (isSendSuccessful(responseMap)) {

                        logger.info("SMS sent successfully to number: {}", number);

                        Long fivemins = 300000L; // 5 mins expressed in milliseconds

                        Long currentTimeStamp = System.currentTimeMillis() + fivemins;
                        Optional<Otp> findbyuser = otpRepository.findByUserName(userName);
                        if (findbyuser.isPresent()) {
                            otpRepository.delete(findbyuser.get());
                        }
                        Otp otp = new Otp();
                        otp.setOtp(Otp);
                        otp.setUserName(userName);
                        otp.setExpiryTime(currentTimeStamp);
                        otpRepository.save(otp);
                        return true;
                    } else {
                        logger.info("SMS send attempt {} failed for number: {}", attempts + 1, number);
                    }
                } else {
                    logger.error("An error occurred : {}", responseMap);
                }
            } catch (Exception e) {
                logger.error("An error occurred while sending SMS to number: {}", number, e);
            }
        }
        logger.warn("Failed to send SMS after {} attempts for number: {}", MAX_ATTEMPTS, number);
        return false;
    }

    private boolean isSendSuccessful(Map<String, String> responseMap) {
        String code = responseMap.get("code");
        String message = responseMap.get("message");
        if (code.equalsIgnoreCase("ok") && message.equalsIgnoreCase("Successfully Sent")) {
            return true;
        } else {
            return false;
        }
    }





    public boolean sendReferRequest(String number, String smsText, String userName, String userId) {

        SmsPayload payload = new SmsPayload();

        String phoneNumber = countryCode + number;
        payload.setTo(phoneNumber);
        payload.setFrom(smsSenderId);
        payload.setType(smsType);
        payload.setChannel(channel);
        payload.setApi_key(token);
        payload.setSms(smsText);
        logger.info(userName);
        String url = baseUrl + smsApi;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<SmsPayload> request = new HttpEntity<>(payload, headers);
        String jsonPayload = null;
        ObjectMapper mapper = new ObjectMapper();
        try {
            jsonPayload = mapper.writeValueAsString(request.getBody());
            logger.info("Request Body: " + jsonPayload);
        } catch (Exception e) {
            e.printStackTrace();
        }

        for (int attempts = 0; attempts < MAX_ATTEMPTS; attempts++) {
            try {


                Unirest.setTimeouts(0, 0);
                HttpResponse<String> response = Unirest.post(url)
                        .header("Content-Type", "application/json")
                        .body(jsonPayload)
                        .asString();

                logger.info("Response ::: " + response.getBody());
                Map<String, String> responseMap = new HashMap<>();
                try {
                    responseMap = mapper.readValue(response.getBody(), HashMap.class);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                logger.info("responseMap ::: " + responseMap);

                // Validate response
                if (responseMap.containsKey("code")) {

                    if (isSendSuccessful(responseMap)) {

                        logger.info("SMS sent successfully to number: {}", number);

                        Optional<Otp> findbyuser = otpRepository.findByUserName(userName);
                        if (findbyuser.isPresent()) {
                            otpRepository.delete(findbyuser.get());
                        }
                        CustomerRefer customerRefer = new CustomerRefer();
                        customerRefer.setSmsText(smsText);
                        customerRefer.setUserName(userName);
                        customerRefer.setPhoneNumber(number);
                        customerRefer.setCreatedAt(new Date());
                        customerReferRepository.save(customerRefer);
                        return true;
                    } else {
                        logger.info("SMS send attempt {} failed for number: {}", attempts + 1, number);
                    }
                } else {
                    logger.error("An error occurred : {}", responseMap);
                }
            } catch (Exception e) {
                logger.error("An error occurred while sending SMS to number: {}", number, e);
            }
        }
        logger.warn("Failed to send SMS after {} attempts for number: {}", MAX_ATTEMPTS, number);
        return false;
    }















    @Getter
    @Setter
    static class SmsPayload {
        private String to;  // phoneNumber
        private String from; // senderId
        private String sms;   // textmessage
        private String type;
        private String channel;
        private String api_key;

    }

}
