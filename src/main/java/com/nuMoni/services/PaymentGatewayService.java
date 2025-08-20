package com.nuMoni.services;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.json.Json;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.http.exceptions.UnirestException;
import com.nuMoni.dao.*;
import com.nuMoni.dto.*;
import com.nuMoni.model.*;
import com.nuMoni.utils.AesUtil;
import com.nuMoni.utils.DateUtill;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Component
public class PaymentGatewayService {


    private static final Logger log = LoggerFactory.getLogger(PaymentGatewayService.class);


    @Value("${api_key}")
    private String apiKey;

    @Value("${partner}")
    private String partner;

    @Value("${horizon_base_url}")
    private String baseUrl;

    @Value("${aggregator_name}")
    private String aggregatorName;

    @Value("${transfer_pin}")
    private String transferPin;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CustomerDetailsRepository customerDetailsRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    WalletRepository walletRepository;

    @Autowired
    CustomerAddMoneyRepository customerAddMoneyRepository;

    @Autowired
    CustomerWalletLedgerRepository customerWalletLedgerRepository;

    @Autowired
    KudaNotificationRepository kudaNotificationRepository;

    @Autowired
    DateUtill dateUtill;

    @Autowired
    MerchantDetailsRepository merchantDetailsRepository;

    @Autowired
    NuMoniTransactionSuccessRepository nuMoniTransactionSuccessRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    MerchantWalletLedgerRepository merchantWalletLedgerRepository;


    public void createVirtualAccount(CustomerDetails customerDetails) {

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);
        objectMapper.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
        Map<String, String> reqMap = new HashMap<>();
        reqMap.put("partner", partner);
        reqMap.put("fullName", customerDetails.getName()+ "_" +customerDetails.getId() );
        reqMap.put("aggregatorName", aggregatorName);

        String token = getToken();
        try {
            String url = baseUrl+"/v2/accountTopup/createKudaAccount";
            String reqString = objectMapper.writeValueAsString(reqMap);
            System.out.println(reqString);
            Unirest.setTimeouts(0, 0);
            HttpResponse<String> response = Unirest.post(url)
                    .header("Authorization", token)
                    .header("Content-Type", "application/json")
                    .body(reqString)
                    .asString();

            System.out.println("  ############# ");
            System.out.println("  response ===  " + response.getBody());
            System.out.println("  ############# ");

            HorizonPayResponse stringMap = objectMapper.readValue(response.getBody(), HorizonPayResponse.class);
            System.out.println("code  " + stringMap.getCode());
            System.out.println("msg  " + stringMap.getMsg());
            if ((stringMap.getCode() == 200) && (stringMap.getMsg().equalsIgnoreCase("success"))) {
                System.out.println("  ############# ");
                System.out.println("  data ===  " + stringMap.getData().getKudaNumber());
                System.out.println("  data ===  " + stringMap.getData().getAggregatorName());
                System.out.println("  data ===  " + stringMap.getData().getUsername());
                System.out.println("  data ===  " + stringMap.getData().getFullName());
                System.out.println("  ############# ");
                String kudaNumber = stringMap.getData().getKudaNumber();
                String kudaAccountHolderName = stringMap.getData().getFullName();
                System.out.println(kudaNumber);
                customerDetails.setKudaAccountNumber(kudaNumber);
                customerDetails.setKudaAccountHolderName(kudaAccountHolderName);
                CustomerDetails customerDetails1 = customerDetailsRepository.save(customerDetails);
                customerDetails = customerDetails1;
            }

        } catch (UnirestException | JsonProcessingException e) {
            e.printStackTrace();
        }

    }


    public String getToken() {

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, String> reqMap = new HashMap<>();
        reqMap.put("partner", partner);
        reqMap.put("apiKey", apiKey);

        System.out.println("reqMap" + reqMap);

        try {
            String url = baseUrl+"/v2/getToken";
            String reqString = objectMapper.writeValueAsString(reqMap);

            Unirest.setTimeouts(0, 0);
            HttpResponse<String> response = Unirest.post(url)
                    .header("Content-Type", "application/json")
                    .body(reqString)
                    .asString();
            System.out.println(response);

            Map<String, String> stringMap = objectMapper.readValue(response.getBody(), HashMap.class);
            System.out.println("response" + stringMap);
            if (stringMap.containsKey("code") && stringMap.get("msg").toString().equalsIgnoreCase("success")) {
                return stringMap.get("data");
            }
        } catch (UnirestException | JsonProcessingException e) {
            e.printStackTrace();
        }
        return null;
    }

    
    public String getWalletBalance() {

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, String> reqMap = new HashMap<>();
        reqMap.put("partner", partner);

        System.out.println("reqMap" + reqMap);
        String token = getToken();
        try {
            String url = baseUrl+"/v2/transfer/balance";
            String reqString = objectMapper.writeValueAsString(reqMap);

            Unirest.setTimeouts(0, 0);
            HttpResponse<String> response = Unirest.post(url)
                    .header("Authorization", token)
                    .header("Content-Type", "application/json")
                    .body(reqString)
                    .asString();
            System.out.println(response);

            WalletResponseDTO wallet = objectMapper.readValue(response.getBody(), WalletResponseDTO.class);
            System.out.println("response" + wallet);
            if (wallet.getCode() != null && wallet.getMsg().equalsIgnoreCase("success")) {
                System.out.println(wallet.getData().get("availableBalance"));
                return  wallet.getData().get("availableBalance");
            }
        } catch (UnirestException | JsonProcessingException e) {
            e.printStackTrace();
        }
        return null;
    }





    public String getTransfer(Map<String, String> reqMap) {

        ObjectMapper objectMapper = new ObjectMapper();
        reqMap.put("partner", partner);
        reqMap.put("sessionid", "NA");
        reqMap.put("description", "NA");
        reqMap.put("transferpin", transferPin);

        System.out.println("reqMap" + reqMap);


        String token = getToken();
        try {
            String url = baseUrl+"/v2/transfer/transcation";
            String reqString = objectMapper.writeValueAsString(reqMap);
            System.out.println(reqString);
            Unirest.setTimeouts(0, 0);
            HttpResponse<String> response = Unirest.post(url)
                    .header("Authorization", token)
                    .header("Content-Type", "application/json")
                    .body(reqString)
                    .asString();

            return response.getBody();
        } catch (UnirestException | JsonProcessingException e) {
            e.printStackTrace();
        }
        return null;
    }



    
    public String getOrderStatus(String orderNo) {

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String,String> reqMap = new HashMap<>();
        reqMap.put("orderNo", orderNo);

        System.out.println("reqMap" + reqMap);


        String token = getToken();
        try {
            String url = baseUrl+"/v2/transfer/transcation";
            String reqString = objectMapper.writeValueAsString(reqMap);
            System.out.println(reqString);
            Unirest.setTimeouts(0, 0);
            HttpResponse<String> response = Unirest.post(url)
                    .header("Authorization", token)
                    .header("Content-Type", "application/json")
                    .body(reqString)
                    .asString();

            return response.getBody();
        } catch (UnirestException | JsonProcessingException e) {
            e.printStackTrace();
        }
        return null;
    }



    public Map<String,String> getHorizonPayBankList() {
        Map<String,String> resultMap = new HashMap<>();
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String,String> reqMap = new HashMap<>();
        reqMap.put("partner",partner);
        System.out.println("reqMap" + reqMap);
        String token = getToken();
        try {
            String url = baseUrl+"/v2/transfer/banklist";
            String reqString = objectMapper.writeValueAsString(reqMap);
            System.out.println(reqString);
            Unirest.setTimeouts(0, 0);
            HttpResponse<String> response = Unirest.post(url)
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
        System.out.println("resultMap"+resultMap);
        return resultMap;
    }



    public void checkUSer(String username) {

        Optional<User> user = userRepository.findByUserName(username);
        Optional<CustomerDetails> customerDetails = customerDetailsRepository.findByUserId(user.get().getId());
        createVirtualAccount(customerDetails.get());
    }


    public void saveKudaNotificationCheck(KudaNotificationDTO kudaNotification) {

        ObjectMapper mapper = new ObjectMapper();
        try {
            log.info(" Kuda Notification decryptPayLoad  ===  {} " );
            log.info(" {} ");
            KudaNotification kuda = new KudaNotification(kudaNotification);
            //kuda.setRawKudaNotification(decryptPayLoad);
            kuda = kudaNotificationRepository.save(kuda);
            if (kuda != null && kuda.getOrderTypeId().equalsIgnoreCase("5")
                    && (kuda.getTransName() != null && kuda.getTransName().equalsIgnoreCase("ACCOUNTTOPUP"))) {
                saveCustomerWalletTopUp(kudaNotification);
            } else if (kuda != null && kuda.getOrderTypeId().equalsIgnoreCase("9")
                    && (kuda.getTransName() != null && kuda.getTransName().equalsIgnoreCase("TRANSFER"))) {

                //saveMerchantWalletPayout(kudaNotification, decryptPayLoad);
            }
            log.info(" Kuda Notification Service Method END {} ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void saveCustomerWalletTopUp(KudaNotificationDTO kudaNotification) {


        Optional<CustomerDetails> customerDetails = customerDetailsRepository.findByKudaAccountNumber(kudaNotification.getDestAcct());
        if (customerDetails.isPresent()) {

            CustomerAddMoney addMoney = new CustomerAddMoney();
            addMoney.setUserId(customerDetails.get().getUserId());
            addMoney.setCustomerId(customerDetails.get().getId());
            //Double trnAmt = Double.valueOf(kudaNotification.getOrigAmt());
            //String input = kudaNotification.getTransAmt();
            String origAmt = kudaNotification.getOrigAmt();
            String transAmt = kudaNotification.getTransAmt();
            String fee = kudaNotification.getFee();
            double number = Double.parseDouble(origAmt.replace(",", ""));
            Double convOrigAmt = Double.valueOf(number);
            addMoney.setTransactionAmount(convOrigAmt);
            Double bonus = (convOrigAmt / 100.0) * 5;
            addMoney.setBonusAmount(bonus);
            Double totalAmount = convOrigAmt + bonus;
            addMoney.setTotalAmount(totalAmount);
            CustomerAddMoney res = customerAddMoneyRepository.save(addMoney);
            updateAddMoneyCustomerWalletLeger(res, kudaNotification);

        } else {
            log.info(" Customer Not Found .....  KUDA NUMBER {} " + kudaNotification.getDestAcct());
        }

    }


    public void updateAddMoneyCustomerWalletLeger(CustomerAddMoney addMoney, KudaNotificationDTO kudaNotification) {
        String fee = kudaNotification.getFee();
        double feeAmount = Double.parseDouble(fee.replace(",", ""));
        CustomerWalletLedger walletLeger = new CustomerWalletLedger();
        walletLeger.setCustomerId(addMoney.getCustomerId());
        walletLeger.setCreatedDt(dateUtill.getNGDate());
        walletLeger.setUpdatedDt(dateUtill.getNGDate());
        walletLeger.setUserId(addMoney.getUserId());
        walletLeger.setType("LOAD_MONEY");
        walletLeger.setNumoni_transaction_ref_id(addMoney.getId());
        walletLeger.setTrn_type("C");
        walletLeger.setTrn_in_amount(addMoney.getTransactionAmount());
        walletLeger.setFee(feeAmount);
        Double amount = 0.0;
        Optional<Wallet> walletOptional = walletRepository.findByUserId(addMoney.getCustomerId());
        Wallet wallet = null;
        if (walletOptional.isPresent()) {
            wallet = walletOptional.get();
            amount = wallet.getAmount() + addMoney.getTransactionAmount();
        } else {
            wallet = new Wallet();
            wallet.setUserId(addMoney.getCustomerId());
            wallet.setCreatedDt(dateUtill.getNGDate());
            amount = addMoney.getTransactionAmount();
        }
        wallet.setAmount(amount);
        walletLeger.setBalance_amount(amount);
        walletLeger.setTransactionNo(kudaNotification.getOrderNo());
        walletLeger.setTransactionId(kudaNotification.getRrn());
        CustomerWalletLedger customerWalletLedgerRes = customerWalletLedgerRepository.save(walletLeger);
        Wallet walletRes = walletRepository.save(wallet);
        updateSuccessTransaction(customerWalletLedgerRes);
        /*Optional<CustomerWalletLedger> customerWalletLedger = customerWalletLedgerRepository.findByCustomerIdAndType(addMoney.getCustomerId(), "BONUS");
        if (!customerWalletLedger.isPresent()) {
            updateAddMoneyBonusCustomerWalletLeger(addMoney, customerWalletLedgerRes, walletRes);
        }*/

        updateAddMoneyBonusCustomerWalletLeger(addMoney, customerWalletLedgerRes, walletRes);
    }


    private void updateSuccessTransaction(CustomerWalletLedger customerWalletLedger) {

        NuMoniTransactionSuccess nuMoni = new NuMoniTransactionSuccess(customerWalletLedger);
        nuMoni.setCreatedDt(dateUtill.getNGDate());
        nuMoniTransactionSuccessRepository.save(nuMoni);

    }

    public void updateAddMoneyBonusCustomerWalletLeger(CustomerAddMoney addMoney, CustomerWalletLedger walletLedger, Wallet wallet) {
        CustomerWalletLedger walletLeger = new CustomerWalletLedger();
        walletLeger.setCustomerId(addMoney.getCustomerId());
        walletLeger.setCreatedDt(walletLedger.getCreatedDt());
        walletLeger.setUpdatedDt(walletLedger.getUpdatedDt());
        walletLeger.setUserId(addMoney.getUserId());
        walletLeger.setType("BONUS");
        walletLeger.setNumoni_transaction_ref_id(addMoney.getId());
        walletLeger.setTrn_type("C");
        walletLeger.setTrn_in_amount(addMoney.getBonusAmount());
        Double amount = 0.0;
        amount = wallet.getAmount() + addMoney.getBonusAmount();
        wallet.setAmount(amount);
        walletLeger.setBalance_amount(amount);
        walletLeger.setTransactionId(walletLedger.getTransactionId());
        walletLeger.setTransactionNo(walletLedger.getTransactionNo());
        CustomerWalletLedger customerWalletLedger = customerWalletLedgerRepository.save(walletLeger);
        walletRepository.save(wallet);
        updateSuccessTransaction(customerWalletLedger);
    }



    private void saveMerchantWalletPayout(KudaNotificationDTO kudaNotification, String decryptPayLoad) {

        Optional<MerchantWalletLedger> merchantWalletLedger = merchantWalletLedgerRepository.findByOrderNo(kudaNotification.getOrderNo());
        if (merchantWalletLedger.isPresent()) {
            MerchantWalletLedger walletLedger = merchantWalletLedger.get();
            walletLedger.setFee(Double.valueOf(kudaNotification.getFee()));
            walletLedger.setRawHorizonReceiveWebHookResponse(decryptPayLoad);
            walletLedger.setStatus(kudaNotification.getOrderMsg());
            merchantWalletLedgerRepository.save(walletLedger);
        } else {
            log.info(" WalletPayout .....  KUDA NUMBER {} " + kudaNotification.getOrderNo());
        }

    }



    public void saveKudaNotification(String payLoadText) {

        ObjectMapper mapper = new ObjectMapper();
        try {
            Map<String, String> map = mapper.readValue(payLoadText, HashMap.class);

            log.info(" Kuda Notification JsonMap  ===  {} " + map);
            log.info(" {} ");
            log.info(" Kuda Notification Encrypt Data  === {}  " + map.get("EncryptedData"));
            log.info(" {} ");

            String decryptPayLoad = AesUtil.decryptAES(map.get("EncryptedData"));

            log.info(" Kuda Notification decryptPayLoad  ===  {} " + decryptPayLoad);
            log.info(" {} ");
            KudaNotificationDTO kudaNotification = mapper.readValue(decryptPayLoad, KudaNotificationDTO.class);
            KudaNotification kuda = new KudaNotification(kudaNotification);
            kuda.setRawKudaNotification(decryptPayLoad);
            kuda = kudaNotificationRepository.save(kuda);
            if (kuda != null && kuda.getOrderTypeId().equalsIgnoreCase("5")
                    && (kuda.getTransName() != null && kuda.getTransName().equalsIgnoreCase("ACCOUNTTOPUP"))) {

                saveCustomerWalletTopUp(kudaNotification);

            } else if (kuda != null && kuda.getOrderTypeId().equalsIgnoreCase("9")
                    && (kuda.getTransName() != null && kuda.getTransName().equalsIgnoreCase("TRANSFER"))) {

                saveMerchantWalletPayout(kudaNotification, decryptPayLoad);
            }
            log.info(" Kuda Notification Service Method END {} ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }







}
