package com.nuMoni.services;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.nuMoni.dao.*;

import com.nuMoni.dto.PageDataDto;
import com.nuMoni.exception.ResourceNotFoundException;
import com.nuMoni.model.*;
import com.nuMoni.payload.request.InvoiceRequest;
import com.nuMoni.payload.response.InvoiceResponse;
import com.nuMoni.payload.response.MerchantTransaction;
import com.nuMoni.payload.response.MerchantTransactionResponse;
import com.nuMoni.utils.DateUtill;
import com.nuMoni.utils.S3Utill;
import com.nuMoni.utils.UserThreadLocal;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class InvoiceService {


    @Autowired
    InvoiceRepository invoiceRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    UserImageRepository userImageRepository;

    @Autowired
    PaymentDetailsRepository paymentDetailsRepository;

    @Autowired
    WalletRepository walletRepository;

    @Autowired
    CustomerDetailsRepository customerDetailsRepository;

    @Autowired
    CustomerWalletLedgerRepository customerWalletLedgerRepository;


    @Autowired
    MerchantWalletLedgerRepository merchantWalletLedgerRepository;

    @Autowired
    MerchantDetailsRepository merchantDetailsRepository;

    @Autowired
    S3Utill s3Utill;


    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    DateUtill dateUtill;

    @Autowired
    PaymentGatewayService paymentGatewayService;

    @Autowired
    NuMoniTransactionSuccessRepository nuMoniTransactionSuccessRepository;

    @Autowired
    NuMoniTransactionFailureRepository nuMoniTransactionFailureRepository;


    public ResponseEntity<?> makePaymentOrder(InvoiceRequest request, String username) {

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        Optional<MerchantDetails> merchantDetails = merchantDetailsRepository.findById(request.getMerchantId());
        if (!merchantDetails.isPresent()) {
            return new ResponseEntity<>(new Status("404", "Merchant Not Valid!!!!!"), HttpStatus.OK);
        } else {
            BankInformation bankInformation = getBankInformation(merchantDetails.get().getUserId());
            if (bankInformation != null) {
                /*Map<String,String> bankCode = paymentGatewayService.getHorizonPayBankList();
                System.out.println("code == "+bankCode);
                if (!bankCode.containsKey(bankInformation.getBankname())) {
                    return new ResponseEntity<>(new Status("404", "Merchant Bank Account NotIn HoriZonPay Please Contact Our Support Team!!! "), HttpStatus.NOT_FOUND);
                }*/
                if (bankInformation.getBankTransferCode() == null || bankInformation.getBankTransferCode().isEmpty()) {
                    return new ResponseEntity<>(new Status("404", "Merchant Bank Account NotIn HoriZonPay Please Contact Our Support Team!!! "), HttpStatus.NOT_FOUND);
                }
            } else {
                return new ResponseEntity<>(new Status("404", "Merchant Bank Account Not Valid!!!! "), HttpStatus.NOT_FOUND);
            }
        }

        Double totalAmount = request.getAmount() + request.getTipAmount();

        Optional<CustomerDetails> customerDetailsOptional = customerDetailsRepository.findById(request.getCustomerId());
        if (!customerDetailsOptional.isPresent()) {

            Optional<Wallet> walletOptional = walletRepository.findByUserId(request.getCustomerId());

            if (!walletOptional.isPresent()) {
                Double amount = walletOptional.get().getAmount();
                if (amount == null) {
                    return new ResponseEntity<>(new Status("402", "Insufficient balance"), HttpStatus
                            .PAYMENT_REQUIRED);
                } else if (amount < 0) {
                    return new ResponseEntity<>(new Status("402", "Insufficient balance"), HttpStatus
                            .PAYMENT_REQUIRED);
                } else if (amount >= totalAmount) {
                    System.out.println("Sufficient balance");
                } else {
                    return new ResponseEntity<>(new Status("402", "Insufficient balance"), HttpStatus
                            .PAYMENT_REQUIRED);
                }
            } else {
                if (customerDetailsOptional.get().getKudaAccountNumber() != null) {
                    return new ResponseEntity<>(new Status("402", "Please go to Topup the This Kuda Account Number " + customerDetailsOptional.get().getKudaAccountNumber()), HttpStatus
                            .PAYMENT_REQUIRED);
                } else {
                    return new ResponseEntity<>(new Status("402", "Please Contact OurSupportTeam "), HttpStatus.PAYMENT_REQUIRED);
                }
            }

        }

        String invoiceNo = UUID.randomUUID().toString();
        Invoice invoice = new Invoice();
        invoice.setInvoiceNo(invoiceNo);
        invoice.setUserId(user.getId());
        invoice.setMerchantId(request.getMerchantId());
        invoice.setInvoiceAmount(request.getAmount());
        invoice.setDealId(request.getDealId());
        invoice.setTipAmount(request.getTipAmount());
        invoice.setCustomerUserId(user.getId());
        invoice.setCustomerId(request.getCustomerId());
        invoice.setMerchantUserId(request.getMerchantUserId());

        invoice.setTotalAmount(totalAmount);
        Invoice res = invoiceRepository.save(invoice);
        InvoiceResponse invoiceResponse = new InvoiceResponse(res);
        PaymentDetails payment = new PaymentDetails();
        payment.setInvoiceNo(res.getInvoiceNo());
        payment.setInvoiceRefId(res.getId());
        payment.setMerchantId(res.getMerchantId());
        payment.setInvoiceAmount(res.getTotalAmount());
        payment.setTransactionFeesPercentage(10.0);
        Double transactionFee = (res.getTotalAmount() / 100.0) * 10.0;
        payment.setTransactionFees(transactionFee);
        Double transferAmount = (res.getTotalAmount() / 100.0) * 90.0;
        payment.setTransferAmount(transferAmount);
        PaymentDetails paymentDetails = paymentDetailsRepository.save(payment);
        updateMerchantPaymentLedger(res, paymentDetails);
        invoiceResponse.setStatus(true);
        return new ResponseEntity<InvoiceResponse>(invoiceResponse, HttpStatus.OK);

    }


    private void updateMerchantPaymentLedger(Invoice invoice, PaymentDetails payment) {


        //transaction unique No
        String trnNo = UUID.randomUUID().toString();
        // debit customer transaction first
        Boolean customerTransaction = updateCustomerPaymentLedger(invoice, payment, trnNo);

        if (customerTransaction) {

            try {

                MerchantWalletLedger walletLeger = new MerchantWalletLedger();

                walletLeger.setMerchantId(invoice.getMerchantId());
                walletLeger.setCustomerId(invoice.getCustomerId());
                walletLeger.setTransactionNo(trnNo);
                walletLeger.setTransactionId(trnNo);
                walletLeger.setCreatedDt(dateUtill.getNGDate());
                walletLeger.setUpdatedDt(dateUtill.getNGDate());
                walletLeger.setType("SALES");
                walletLeger.setInvoiceRefId(invoice.getId());
                walletLeger.setInvoiceNo(invoice.getInvoiceNo());
                walletLeger.setNumoni_transaction_ref_id(payment.getId());
                walletLeger.setTrn_type("C");
                walletLeger.setTrn_in_amount(payment.getInvoiceAmount());
                Double amount = 0.0;
                Optional<Wallet> walletOptional = walletRepository.findByUserId(invoice.getMerchantId());
                Wallet wallet = null;
                if (walletOptional.isPresent()) {
                    wallet = walletOptional.get();
                    amount = wallet.getAmount() + payment.getInvoiceAmount();
                } else {
                    wallet = new Wallet();
                    wallet.setUserId(invoice.getMerchantId());
                    wallet.setCreatedDt(dateUtill.getNGDate());
                    amount = payment.getInvoiceAmount();
                }
                System.out.println("amount == " + amount);
                wallet.setAmount(amount);
                walletLeger.setBalance_amount(amount);
                MerchantWalletLedger merchantWalletLedger = merchantWalletLedgerRepository.save(walletLeger);
                walletRepository.save(wallet);
                updateSuccessTransaction(merchantWalletLedger);
                // Debit ServiceFee At merchant
                Boolean serviceFee = updateServiceFeeMerchantPaymentLedger(invoice, payment, merchantWalletLedger);

                if (!serviceFee) {
                    updateFailureServiceFee(merchantWalletLedger, "SERVICE_FEE");
                }
                // From NuMoni  to  Merchant PayOut
                Boolean payOut = updatePayOutMerchantPaymentLedger(invoice, payment, merchantWalletLedger);
                if (!payOut) {
                    updateFailureServiceFee(merchantWalletLedger, "PAY_OUT");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    //payment gate way response
    public void updateTransferMoneyPaymentGateWayService(MerchantWalletLedger merchantWalletLedger) {
        String trnNo = UUID.randomUUID().toString();
        merchantWalletLedger.setTransactionNo(trnNo);
        merchantWalletLedger.setTransactionId(trnNo);
    }


    private boolean updateServiceFeeMerchantPaymentLedger(Invoice invoice, PaymentDetails payment, MerchantWalletLedger merchantWalletLedger) {
        Boolean transaction = true;
        try {
            MerchantWalletLedger walletLeger = new MerchantWalletLedger();
            walletLeger.setMerchantId(invoice.getMerchantId());
            walletLeger.setCustomerId(invoice.getCustomerId());
            walletLeger.setCreatedDt(dateUtill.getNGDate());
            walletLeger.setUpdatedDt(dateUtill.getNGDate());
            walletLeger.setType("SERVICE_FEE");
            walletLeger.setNumoni_transaction_ref_id(payment.getId());
            walletLeger.setTrn_type("D");
            walletLeger.setTrn_out_amount(payment.getTransactionFees());
            walletLeger.setTransactionId(merchantWalletLedger.getTransactionId());
            walletLeger.setInvoiceRefId(invoice.getId());
            walletLeger.setInvoiceNo(invoice.getInvoiceNo());
            walletLeger.setTransactionNo(merchantWalletLedger.getTransactionNo());
            walletLeger.setTransactionId(merchantWalletLedger.getTransactionId());
            Double amount = 0.0;
            Optional<Wallet> walletOptional = walletRepository.findByUserId(invoice.getMerchantId());
            Wallet wallet = null;
            if (walletOptional.isPresent()) {
                wallet = walletOptional.get();
                amount = wallet.getAmount() - payment.getTransactionFees();
            }
            wallet.setAmount(amount);
            walletLeger.setBalance_amount(amount);
            MerchantWalletLedger result = merchantWalletLedgerRepository.save(walletLeger);
            updateSuccessTransaction(result);
            walletRepository.save(wallet);
        } catch (Exception e) {
            transaction = false;
        }
        return transaction;
    }

    private Boolean updatePayOutMerchantPaymentLedger(Invoice invoice, PaymentDetails payment, MerchantWalletLedger merchantWalletLedger) {

        Boolean transaction = true;
        Map<String, String> res = transfer(invoice, payment, merchantWalletLedger);
        System.out.println("res  == " + res);
        if (res.containsKey("orderno") && (res.get("orderno") != null && !res.get("orderno").isEmpty())) {
            MerchantWalletLedger walletLeger = new MerchantWalletLedger();
            walletLeger.setMerchantId(invoice.getMerchantId());
            walletLeger.setCustomerId(invoice.getCustomerId());
            walletLeger.setCreatedDt(dateUtill.getNGDate());
            walletLeger.setUpdatedDt(dateUtill.getNGDate());
            walletLeger.setType("PAY_OUT");
            walletLeger.setNumoni_transaction_ref_id(payment.getId());
            walletLeger.setTrn_type("D");
            walletLeger.setTrn_out_amount(payment.getTransferAmount());
            walletLeger.setTransactionId(merchantWalletLedger.getTransactionId());
            walletLeger.setInvoiceRefId(invoice.getId());
            walletLeger.setInvoiceNo(invoice.getInvoiceNo());
            walletLeger.setOrderNo(res.get("orderno"));
            if(res.containsKey("fees")) {
                walletLeger.setFee(Double.valueOf(res.get("fees")));
            }
            walletLeger.setRawHorizonSentResponse(res.get("response"));
            Double amount = 0.0;
            Optional<Wallet> walletOptional = walletRepository.findByUserId(invoice.getMerchantId());
            Wallet wallet = null;
            if (walletOptional.isPresent()) {
                wallet = walletOptional.get();
                amount = wallet.getAmount() - payment.getTransferAmount();
            }
            wallet.setAmount(amount);
            walletLeger.setBalance_amount(amount);
            MerchantWalletLedger result = merchantWalletLedgerRepository.save(walletLeger);
            updateSuccessTransaction(result);
            walletRepository.save(wallet);
        } else {
            transaction = false;
        }
        return transaction;
    }


    private Map<String, String> transfer(Invoice invoice, PaymentDetails payment, MerchantWalletLedger merchantWalletLedger) {

        Map<String, String> responseString = new HashMap<>();

        Optional<MerchantDetails> merchantDetails = merchantDetailsRepository.findById(invoice.getMerchantId());
        if (merchantDetails.isPresent()) {
            BankInformation bankInformation = getBankInformation(merchantDetails.get().getUserId());
            if (bankInformation != null) {
                Map<String, String> reqMap = new HashMap<>();
                reqMap.put("destination", bankInformation.getAccountNo());
                reqMap.put("amount", payment.getTransferAmount().toString());
                reqMap.put("description", "Sales");
                if (bankInformation.getAccountHolderName() != null && !bankInformation.getAccountHolderName().isEmpty()) {
                    reqMap.put("receivername", bankInformation.getAccountHolderName());
                } else {
                    reqMap.put("receivername", merchantDetails.get().getBusinessName());
                }
                //Map<String,String> bankCode = paymentGatewayService.getHorizonPayBankList();
                //reqMap.put("bankcode", bankCode.get(bankInformation.getBankname()));
                reqMap.put("bankcode", bankInformation.getBankTransferCode());
                reqMap.put("bankname", bankInformation.getBankname());

                ObjectMapper objectMapper = new ObjectMapper();
                try {
                    String response = paymentGatewayService.getTransfer(reqMap);
                    System.out.println("response" + response);
                    HorizonResponseData responseData = objectMapper.readValue(response, HorizonResponseData.class);
                    System.out.println("responseCode  " + responseData.getCode());
                    if (responseData.getCode() != null && responseData.getMsg().toString().equalsIgnoreCase("success")) {
                        Map<String, String> dataMap = responseData.getData();
                        responseString.put("response", response);
                        responseString.put("orderno", responseData.getData().get("order_no"));
                        responseString.put("status", responseData.getData().get("message"));
                        if(dataMap.containsKey("fees")) {
                            responseString.put("fees", dataMap.get("fees"));
                        }
                    }
                    System.out.println("responseString  " + responseString);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        System.out.println("responseString  " + responseString);
        return responseString;
    }

    private Boolean updateCustomerPaymentLedger(Invoice invoice, PaymentDetails payment, String trnNo) {

        boolean transaction = true;
        try {


            CustomerWalletLedger walletLeger = new CustomerWalletLedger();
            walletLeger.setCustomerId(invoice.getCustomerId());
            walletLeger.setMerchantId(invoice.getMerchantId());
            walletLeger.setCreatedDt(dateUtill.getNGDate());
            walletLeger.setUpdatedDt(dateUtill.getNGDate());
            walletLeger.setUserId(invoice.getUserId());
            walletLeger.setType("PURCHASE");
            walletLeger.setNumoni_transaction_ref_id(payment.getId());
            walletLeger.setTransactionNo(trnNo);
            walletLeger.setTransactionId(trnNo);
            walletLeger.setTrn_type("D");
            walletLeger.setTrn_out_amount(payment.getInvoiceAmount());
            Double amount = 0.0;
            System.out.println("invoice.getCustomerUserId()  " + invoice.getCustomerUserId());
            Optional<Wallet> walletOptional = walletRepository.findByUserId(invoice.getCustomerId());
            Wallet wallet = null;
            if (walletOptional.isPresent()) {
                wallet = walletOptional.get();
                amount = wallet.getAmount() - payment.getInvoiceAmount();
            }
            wallet.setAmount(amount);
            walletLeger.setBalance_amount(amount);
            CustomerWalletLedger customerWalletLedgerRes = customerWalletLedgerRepository.save(walletLeger);
            Wallet walletRes = walletRepository.save(wallet);
            updateSuccessTransaction(customerWalletLedgerRes);
        } catch (Exception e) {
            transaction = false;
        }
        return transaction;
    }


    public ResponseEntity<?> allTransactionList(String username, String id, String name, String fromDate, String toDate, Pageable pageable) {

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        Optional<MerchantDetails> merchantDetails = merchantDetailsRepository.findByUserId(user.getId());

        // 1. Lookup customers
        LookupOperation lookupCustomer = LookupOperation.newLookup()
                .from("customerDetails")
                .localField("customerId")
                .foreignField("_id")
                .as("customer");

        // 1. Unwind product (assuming 1:1)
        UnwindOperation unwindCustomer = Aggregation.unwind("customer", true);


        // 2. Lookup userImage
        LookupOperation lookupUserImage = LookupOperation.newLookup()
                .from("userimage")
                .localField("customer.userId")
                .foreignField("userId")
                .as("image");

        // 2. Unwind product (assuming 1:1)
        UnwindOperation unwindImage = Aggregation.unwind("image", true);

        // 3. Lookup merchant
        LookupOperation lookupMerchant = LookupOperation.newLookup()
                .from("merchantDetails")
                .localField("merchantId")
                .foreignField("_id")
                .as("merchant");

        // 4. Unwind user (optional, if you need user filtering)
        UnwindOperation unwindMerchant = Aggregation.unwind("merchant", true);

        // 5. Match (optional filter by user or product)
        MatchOperation match = getMatchForAppMerchantTransaction(name, id, fromDate, toDate, merchantDetails.get().getId());


        // 6. Group by category
          /*  GroupOperation group = Aggregation.group("customerId")
                    .sum("amount").as("totalAmount")
                    .count().as("orderCount"); */

        // 7. Project final fields
        ProjectionOperation project = Aggregation.project()
                .and("customerId").as("customerId")
                .and("customer.userId").as("customerUserid")
                .and("customer.name").as("customername")
                .and("image.image").as("customerImage")
                .and("merchant.businessName").as("merchantName")
                .and("merchant.businessImagePath").as("merchantImage")
                .and("merchant.userId").as("merchantUserid")
                .and("merchantId").as("merchantId")
                .and("createdDt").as("createdDt")
                .and("type").as("type")
                .and("transactionId").as("transactionId")
                .and("trn_type").as("trnType")
                .and("trn_in_amount").as("trnInAmount")
                .and("trn_out_amount").as("trnOutAmount")
                .and("balance_amount").as("balanceAmount")
                .and("status").as("status")
                .andExclude("_id");

        // 8. Sort by createdDt
        SortOperation sort = Aggregation.sort(Sort.by(Sort.Direction.DESC, "createdDt"));

        int skip = pageable.getPageNumber() * pageable.getPageSize();

        int size = pageable.getPageSize();


        // 9. Pagination
        SkipOperation skipOp = Aggregation.skip((long) skip);

        LimitOperation limitOp = Aggregation.limit(size);

        // Final Aggregation Pipeline
        Aggregation aggregation = null;
        if (match != null) {

            aggregation = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,
                    match,
                    project,
                    sort,
                    skipOp,
                    limitOp
            );
        } else {
            aggregation = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,

                    project,
                    sort,
                    skipOp,
                    limitOp
            );
        }

        // Execute
        AggregationResults<MerchantTransaction> results = mongoTemplate.aggregate(
                aggregation, "merchant_wallet_ledger", MerchantTransaction.class);

        List<MerchantTransaction> list = results.getMappedResults();

        // Get total count (repeat aggregation up to group)
        Aggregation countAgg = null;
        if (match != null) {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,
                    match
            );
        } else {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant

            );
        }

        long total = mongoTemplate.aggregate(countAgg, "merchant_wallet_ledger", Document.class)
                .getMappedResults().size();


        int pages = getPages(pageable.getPageSize(), total);
        int currentPage = pageable.getPageNumber();

        if (!list.isEmpty()) {
            List<MerchantTransactionResponse> result = list.stream().map(data -> {
                MerchantTransactionResponse transactionResponse = new MerchantTransactionResponse(data);
                if (transactionResponse.getCustomerImageURl() != null && !transactionResponse.getCustomerImageURl().isEmpty()) {
                    transactionResponse.setCustomerImageURl(s3Utill.getImageUrl(transactionResponse.getCustomerImageURl()));
                }
                if (transactionResponse.getMerchantImageURl() != null && !transactionResponse.getMerchantImageURl().isEmpty()) {
                    transactionResponse.setMerchantImageURl(s3Utill.getImageUrl(transactionResponse.getMerchantImageURl()));
                }
                return transactionResponse;
            }).collect(Collectors.toList());
            PageDataDto<MerchantTransactionResponse> pageData = new PageDataDto(pages, list.size(), currentPage, result);
            return new ResponseEntity<PageDataDto<MerchantTransactionResponse>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<PageDataDto<MerchantTransactionResponse>>(HttpStatus.NOT_FOUND);
        }
    }


    public List<MerchantTransaction> all(String merchantId, String customername) {

        if (merchantId == null) {

            AggregationResults<MerchantTransaction> details = merchantWalletLedgerRepository.findAllMerchantLedger();
            if (!details.getMappedResults().isEmpty()) {
                return details.getMappedResults();
            } else {
                throw new RuntimeException("Merchant not Found");
            }
        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }

    public List<MerchantTransaction> allCustomer(String merchantId, String customername) {


        AggregationResults<MerchantTransaction> details = merchantWalletLedgerRepository.findAllMerchantLedger();
        if (!details.getMappedResults().isEmpty()) {
            return details.getMappedResults();/*.stream().map(data -> {
                MerchantTransactionResponse transactionResponse = new MerchantTransactionResponse(data);
                Optional<UserImage> userImage = userImageRepository.findByUserId(data.getCustomerUserid());
                if(userImage.isPresent()){
                    transactionResponse.setCustomerImageURl(userImage.get().getImage());
                }
                return transactionResponse;
            }).collect(Collectors.toList());*/
        } else {
            throw new RuntimeException("Merchant not Found");
        }

    }


    public List<MerchantTransaction> getTransactionDetails(String transactionId) {


        AggregationResults<MerchantTransaction> details = merchantWalletLedgerRepository.findMerchantLedgerByTransactionId(transactionId);
        if (!details.getMappedResults().isEmpty()) {
            return details.getMappedResults();/*.stream().map(data -> {
                MerchantTransactionResponse transactionResponse = new MerchantTransactionResponse(data);
                Optional<UserImage> userImage = userImageRepository.findByUserId(data.getCustomerUserid());
                if(userImage.isPresent()){
                    transactionResponse.setCustomerImageURl(userImage.get().getImage());
                }
                return transactionResponse;
            }).collect(Collectors.toList());*/
        } else {
            throw new RuntimeException("Merchant not Found");
        }

    }


    public ResponseEntity<?> webAllTransactionList(String merchantName, String merchantId, String customername, String fromDate, String toDate, Pageable pageable) {


        // 1. Lookup customers
        LookupOperation lookupCustomer = LookupOperation.newLookup()
                .from("customerDetails")
                .localField("customerId")
                .foreignField("_id")
                .as("customer");

        // 2. Lookup merchant
        LookupOperation lookupMerchant = LookupOperation.newLookup()
                .from("merchantDetails")
                .localField("merchantId")
                .foreignField("_id")
                .as("merchant");

        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindCustomer = Aggregation.unwind("customer", true);

        // 4. Unwind user (optional, if you need user filtering)
        UnwindOperation unwindMerchant = Aggregation.unwind("merchant", true);

        // 5. Match (optional filter by user or product)
        MatchOperation match = getMatch(customername, merchantName, fromDate, toDate, merchantId);


        // 6. Group by category
          /*  GroupOperation group = Aggregation.group("customerId")
                    .sum("amount").as("totalAmount")
                    .count().as("orderCount"); */

        // 7. Project final fields
        ProjectionOperation project = Aggregation.project()
                .and("customerId").as("customerId")
                .and("customer.userId").as("customerUserid")
                .and("customer.name").as("customername")
                .and("merchant.businessName").as("merchantName")
                .and("merchant.businessImagePath").as("merchantImage")
                .and("merchant.userId").as("merchantUserid")
                .and("merchantId").as("merchantId")
                .and("createdDt").as("createdDt")
                .and("type").as("type")
                .and("transactionId").as("transactionId")
                .and("trn_type").as("trnType")
                .and("trn_in_amount").as("trnInAmount")
                .and("trn_out_amount").as("trnOutAmount")
                .and("balance_amount").as("balanceAmount")
                .andExclude("_id");

        // 8. Sort by createdDt
        SortOperation sort = Aggregation.sort(Sort.by(Sort.Direction.ASC, "createdDt"));

        int skip = pageable.getPageNumber() * pageable.getPageSize();

        int size = pageable.getPageSize();


        // 9. Pagination
        SkipOperation skipOp = Aggregation.skip((long) skip);

        LimitOperation limitOp = Aggregation.limit(size);

        // Final Aggregation Pipeline
        Aggregation aggregation = null;
        if (match != null) {

            aggregation = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupMerchant,
                    unwindCustomer,
                    unwindMerchant,
                    match,
                    project,
                    sort,
                    skipOp,
                    limitOp
            );
        } else {
            aggregation = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupMerchant,
                    unwindCustomer,
                    unwindMerchant,

                    project,
                    sort,
                    skipOp,
                    limitOp
            );
        }

        // Execute
        AggregationResults<MerchantTransaction> results = mongoTemplate.aggregate(
                aggregation, "merchant_wallet_ledger", MerchantTransaction.class);

        List<MerchantTransaction> list = results.getMappedResults();

        // Get total count (repeat aggregation up to group)
        Aggregation countAgg = null;
        if (match != null) {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupMerchant,
                    unwindCustomer,
                    unwindMerchant,
                    match
            );
        } else {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupMerchant,
                    unwindCustomer,
                    unwindMerchant

            );
        }

        long total = mongoTemplate.aggregate(countAgg, "merchant_wallet_ledger", Document.class)
                .getMappedResults().size();


        int pages = getPages(pageable.getPageSize(), total);
        int currentPage = pageable.getPageNumber();


        PageDataDto<MerchantTransaction> pageData = new PageDataDto(pages, list.size(), currentPage, list);
        return new ResponseEntity<PageDataDto<MerchantTransaction>>(pageData, HttpStatus.OK);


    }


    private int getPages(int size, long total) {

        float d = ((float) total / (float) size);
        int pages = (int) Math.ceil(d);
        return pages;

    }


    private MatchOperation getMatch(String customerName, String merchantName, String startDate, String endDate, String merchantId) {
        MatchOperation match = null;
        Date fromDate = null;
        Date toDate = null;
        /*if (startDate != null) {
            fromDate = dateUtill.getStringTODateWkWithStartTime(startDate);
        }

        if (endDate != null) {
            toDate = dateUtill.getStringTODateWkWithEndTime(endDate);
        }*/
        if (startDate != null) {
            LocalDate localDateFrom = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime startOfDayUTC = localDateFrom.atStartOfDay(ZoneOffset.UTC);
            fromDate = Date.from(startOfDayUTC.toInstant());
        }
        if (endDate != null) {
            LocalDate localDateEnd = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime endOfDayUTC = localDateEnd.plusDays(1).atStartOfDay(ZoneOffset.UTC);
            toDate = Date.from(endOfDayUTC.toInstant());
        }

        Criteria criteria = new Criteria();

        List<Criteria> andCriteria = new ArrayList<>();

        if (merchantName != null && !merchantName.isEmpty()) {
            andCriteria.add(Criteria.where("merchant.businessName").regex(merchantName, "i"));
        }

        if (customerName != null && !customerName.isEmpty()) {
            andCriteria.add(Criteria.where("customer.name").regex(customerName, "i"));
        }

        if (merchantId != null) {
            andCriteria.add(Criteria.where("merchantId").is(merchantId));
        }
        if (fromDate != null) {
            andCriteria.add(Criteria.where("createdDt").gte(fromDate));
        }

        if (toDate != null) {
            andCriteria.add(Criteria.where("createdDt").lte(toDate));
        }

        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));
            match = new MatchOperation(criteria);
        }


        return match;
    }




    private MatchOperation getMatchForAppMerchantTransaction(String name, String id, String startDate, String endDate, String merchantId) {
        MatchOperation match = null;
        Date fromDate = null;
        Date toDate = null;
        /*if (startDate != null) {
            fromDate = dateUtill.getStringTODateWkWithStartTime(startDate);
        }

        if (endDate != null) {
            toDate = dateUtill.getStringTODateWkWithEndTime(endDate);
        }*/
        if (startDate != null) {
            LocalDate localDateFrom = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime startOfDayUTC = localDateFrom.atStartOfDay(ZoneOffset.UTC);
            fromDate = Date.from(startOfDayUTC.toInstant());
        }
        if (endDate != null) {
            LocalDate localDateEnd = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime endOfDayUTC = localDateEnd.plusDays(1).atStartOfDay(ZoneOffset.UTC);
            toDate = Date.from(endOfDayUTC.toInstant());
        }

        Criteria criteria = new Criteria();

        List<Criteria> andCriteria = new ArrayList<>();

        if (name != null && !name.isEmpty()) {
            andCriteria.add(new Criteria().orOperator(
                    Criteria.where("merchant.businessName").regex(name, "i"),
                    Criteria.where("customer.name").regex(name, "i")
            ));
        }

        if (id != null && !id.isEmpty()) {
            andCriteria.add(new Criteria().orOperator(
                    Criteria.where("merchant.businessName").is(id),
                    Criteria.where("customer.name").is(id)
            ));
        }

        if (merchantId != null) {
            andCriteria.add(Criteria.where("merchantId").is(merchantId));
        }
        if (fromDate != null) {
            andCriteria.add(Criteria.where("createdDt").gte(fromDate));
        }

        if (toDate != null) {
            andCriteria.add(Criteria.where("createdDt").lte(toDate));
        }

        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));
            match = new MatchOperation(criteria);
        }


        return match;
    }


    public BankInformation getBankInformation(String merchantId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("merchantId").is(merchantId));
        query.with(Sort.by(Sort.Direction.DESC, "createdAt"));
        query.limit(1);
        BankInformation bankInformation = mongoTemplate.findOne(query, BankInformation.class);
        return bankInformation;
    }


    private void updateSuccessTransaction(CustomerWalletLedger customerWalletLedger) {

        NuMoniTransactionSuccess nuMoni = new NuMoniTransactionSuccess(customerWalletLedger);
        nuMoni.setCreatedDt(dateUtill.getNGDate());
        nuMoniTransactionSuccessRepository.save(nuMoni);

    }

    private void updateSuccessTransaction(MerchantWalletLedger customerWalletLedger) {

        NuMoniTransactionSuccess nuMoni = new NuMoniTransactionSuccess(customerWalletLedger);
        nuMoni.setCreatedDt(dateUtill.getNGDate());
        nuMoniTransactionSuccessRepository.save(nuMoni);

    }

    private void updateFailureServiceFee(MerchantWalletLedger customerWalletLedger, String type) {

        NuMoniTransactionFailure nuMoni = new NuMoniTransactionFailure(customerWalletLedger);
        nuMoni.setCreatedDt(dateUtill.getNGDate());
        nuMoni.setType(type);
        nuMoniTransactionFailureRepository.save(nuMoni);

    }

    private void updateFailureServiceFee(CustomerWalletLedger customerWalletLedger, String type) {

        NuMoniTransactionFailure nuMoni = new NuMoniTransactionFailure(customerWalletLedger);
        nuMoni.setCreatedDt(dateUtill.getNGDate());
        nuMoni.setType(type);
        nuMoniTransactionFailureRepository.save(nuMoni);

    }
}
