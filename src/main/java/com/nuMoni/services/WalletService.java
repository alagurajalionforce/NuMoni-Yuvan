package com.nuMoni.services;


import com.nuMoni.dao.*;
import com.nuMoni.dto.PageDataDto;
import com.nuMoni.exception.ResourceNotFoundException;
import com.nuMoni.model.*;
import com.nuMoni.payload.request.AddMoneyRequest;
import com.nuMoni.payload.request.ShareMoneyRequest;
import com.nuMoni.payload.response.AddMoneyResponse;
import com.nuMoni.payload.response.CustomerTransactionResponse;
import com.nuMoni.payload.response.MerchantTransaction;
import com.nuMoni.payload.response.ShareMoneyResponse;
import com.nuMoni.utils.DateUtill;
import com.nuMoni.utils.S3Utill;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class WalletService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    WalletRepository walletRepository;

    @Autowired
    CustomerAddMoneyRepository customerAddMoneyRepository;

    @Autowired
    CustomerShareMoneyRepository customerShareMoneyRepository;

    @Autowired
    CustomerWalletLedgerRepository customerWalletLedgerRepository;

    @Autowired
    CustomerDetailsRepository customerDetailsRepository;

    @Autowired
    UserImageRepository userImageRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    DateUtill dateUtill;


    @Autowired
    S3Utill s3Utill;


    public AddMoneyResponse addMoney(AddMoneyRequest request, String username) {

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        CustomerAddMoney addMoney = new CustomerAddMoney();
        addMoney.setUserId(user.getId());
        addMoney.setCustomerId(request.getCustomerId());
        addMoney.setTransactionAmount(request.getTransactionAmount());
        Double bonus = (request.getTransactionAmount() / 100.0) * 5;
        addMoney.setBonusAmount(bonus);
        Double totalAmount = request.getTransactionAmount() + bonus;
        addMoney.setTotalAmount(totalAmount);
        CustomerAddMoney res = customerAddMoneyRepository.save(addMoney);
        updateAddMoneyCustomerWalletLeger(res);
        AddMoneyResponse response = new AddMoneyResponse(res);
        response.setStatus(true);
        return response;
    }

    public void updateAddMoneyCustomerWalletLeger(CustomerAddMoney addMoney) {
        CustomerWalletLedger walletLeger = new CustomerWalletLedger();
        walletLeger.setCustomerId(addMoney.getCustomerId());
        walletLeger.setCreatedDt(dateUtill.getNGDate());
        walletLeger.setUpdatedDt(dateUtill.getNGDate());
        walletLeger.setUserId(addMoney.getUserId());
        walletLeger.setType("LOAD_MONEY");
        walletLeger.setNumoni_transaction_ref_id(addMoney.getId());
        walletLeger.setTrn_type("C");
        walletLeger.setTrn_in_amount(addMoney.getTransactionAmount());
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
        updateAddWalletPaymentGateWayService(walletLeger);
        CustomerWalletLedger customerWalletLedgerRes = customerWalletLedgerRepository.save(walletLeger);
        Wallet walletRes = walletRepository.save(wallet);
        Optional<CustomerWalletLedger> customerWalletLedger = customerWalletLedgerRepository.findByCustomerIdAndType(addMoney.getCustomerId(), "BONUS");
        if (!customerWalletLedger.isPresent()) {
            updateAddMoneyBonusCustomerWalletLeger(addMoney, customerWalletLedgerRes, walletRes);
        }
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

        customerWalletLedgerRepository.save(walletLeger);
        walletRepository.save(wallet);
    }

    //payment gate way response
    public void updateAddWalletPaymentGateWayService(CustomerWalletLedger customerWalletLedger) {
        String trnNo = UUID.randomUUID().toString();
        customerWalletLedger.setTransactionNo(trnNo);
        customerWalletLedger.setTransactionId(trnNo);
    }

    public ResponseEntity<?> shareMoney(ShareMoneyRequest request, String username) {

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        if (request.getSendCustomerId().equalsIgnoreCase(request.getReceiveCustomerId())) {
            return new ResponseEntity<>(new Status("404", " This is wrong. You should send money to other Customer accounts, not your own Customer Account... "), HttpStatus.OK);
        }

        Optional<CustomerDetails> customerDetailsOptional = customerDetailsRepository.findById(request.getSendCustomerId());
        if (!customerDetailsOptional.isPresent()) {

            Optional<Wallet> walletOptional = walletRepository.findByUserId(request.getSendCustomerId());

            if (!walletOptional.isPresent()) {
                Double amount = walletOptional.get().getAmount();
                if (amount == null) {
                    return new ResponseEntity<>(new Status("402", "Insufficient balance"), HttpStatus
                            .PAYMENT_REQUIRED);
                } else if (amount < 0) {
                    return new ResponseEntity<>(new Status("402", "Insufficient balance"), HttpStatus
                            .PAYMENT_REQUIRED);
                } else if (amount >= request.getTransactionAmount()) {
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
        CustomerShareMoney addMoney = new CustomerShareMoney();
        addMoney.setSentCustomerId(request.getSendCustomerId());
        addMoney.setReceiveCustomerId(request.getReceiveCustomerId());
        addMoney.setTransactionAmount(request.getTransactionAmount());
        addMoney.setTransactionAmount(request.getTransactionAmount());
        CustomerShareMoney res = customerShareMoneyRepository.save(addMoney);
        ShareMoneyResponse response = new ShareMoneyResponse(res);
        updateShareMoneyCustomerWalletLegerForDebit(res);
        updateShareMoneyCustomerWalletLegerForCredit(res);
        response.setStatus(true);
        return new ResponseEntity<ShareMoneyResponse>(response, HttpStatus.OK);
    }

    public void updateShareMoneyCustomerWalletLegerForDebit(CustomerShareMoney shareMoney) {
        CustomerWalletLedger walletLeger = new CustomerWalletLedger();
        walletLeger.setCustomerId(shareMoney.getSentCustomerId());
        walletLeger.setReceiveCustomerId(shareMoney.getReceiveCustomerId());
        walletLeger.setCreatedDt(dateUtill.getNGDate());
        walletLeger.setUpdatedDt(dateUtill.getNGDate());
        walletLeger.setUserId(shareMoney.getUserId());
        walletLeger.setType("SHARE_MONEY_DEBIT");
        walletLeger.setNumoni_transaction_ref_id(shareMoney.getId());
        walletLeger.setTrn_type("D");
        walletLeger.setTrn_out_amount(shareMoney.getTransactionAmount());
        Double amount = 0.0;
        Optional<Wallet> walletOptional = walletRepository.findByUserId(shareMoney.getSentCustomerId());
        Wallet wallet = null;
        if (walletOptional.isPresent()) {
            wallet = walletOptional.get();
            amount = wallet.getAmount() - shareMoney.getTransactionAmount();
        }
        wallet.setAmount(amount);
        walletLeger.setBalance_amount(amount);
        updateAddWalletPaymentGateWayService(walletLeger);
        CustomerWalletLedger customerWalletLedgerRes = customerWalletLedgerRepository.save(walletLeger);
        Wallet walletRes = walletRepository.save(wallet);

    }


    public void updateShareMoneyCustomerWalletLegerForCredit(CustomerShareMoney addMoney) {
        CustomerWalletLedger walletLeger = new CustomerWalletLedger();
        walletLeger.setCustomerId(addMoney.getReceiveCustomerId());
        walletLeger.setSenderCustomerId(addMoney.getSentCustomerId());
        walletLeger.setCreatedDt(dateUtill.getNGDate());
        walletLeger.setUpdatedDt(dateUtill.getNGDate());
        walletLeger.setUserId(addMoney.getUserId());
        walletLeger.setType("SHARE_MONEY_CREDIT");
        walletLeger.setNumoni_transaction_ref_id(addMoney.getId());
        walletLeger.setTrn_type("C");
        walletLeger.setTrn_in_amount(addMoney.getTransactionAmount());
        Double amount = 0.0;
        Optional<Wallet> walletOptional = walletRepository.findByUserId(addMoney.getReceiveCustomerId());
        Wallet wallet = null;
        if (walletOptional.isPresent()) {
            wallet = walletOptional.get();
            amount = wallet.getAmount() + addMoney.getTransactionAmount();
        } else {
            wallet = new Wallet();
            wallet.setUserId(addMoney.getReceiveCustomerId());
            wallet.setCreatedDt(dateUtill.getNGDate());
            amount = addMoney.getTransactionAmount();
        }
        wallet.setAmount(amount);
        walletLeger.setBalance_amount(amount);
        updateAddWalletPaymentGateWayService(walletLeger);
        CustomerWalletLedger customerWalletLedgerRes = customerWalletLedgerRepository.save(walletLeger);
        Wallet walletRes = walletRepository.save(wallet);

    }


    public ResponseEntity<?> allCustomerTransactionList(String username, String name, String fromDate, String toDate, Double amount, String id, Pageable pageable) {

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        Optional<CustomerDetails> customerDetails = customerDetailsRepository.findByUserId(user.getId());

        // 1. Lookup customers
        LookupOperation lookupCustomer = LookupOperation.newLookup()
                .from("customerDetails")
                .localField("customerId")
                .foreignField("_id")
                .as("customer");
        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindCustomer = Aggregation.unwind("customer", true);

        LookupOperation lookupUserImage = LookupOperation.newLookup()
                .from("userimage")
                .localField("customer.userId")
                .foreignField("userId")
                .as("image");

        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindImage = Aggregation.unwind("image", true);


        // 3. Lookup customers
        LookupOperation lookupReceiveCustomer = LookupOperation.newLookup()
                .from("customerDetails")
                .localField("receiveCustomerId")
                .foreignField("_id")
                .as("receiveCustomer");

        // 4. Unwind user (optional, if you need user filtering)
        UnwindOperation unwindReceiveCustomer = Aggregation.unwind("receiveCustomer", true);

        LookupOperation lookupReceiveImage = LookupOperation.newLookup()
                .from("userimage")
                .localField("receiveCustomer.userId")
                .foreignField("userId")
                .as("image");

        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindReceiveImage = Aggregation.unwind("receiveImage", true);

        // 3. Lookup customers
        LookupOperation lookupSenderCustomer = LookupOperation.newLookup()
                .from("customerDetails")
                .localField("senderCustomerId")
                .foreignField("_id")
                .as("senderCustomer");

        // 4. Unwind user (optional, if you need user filtering)
        UnwindOperation unwindSenderCustomer = Aggregation.unwind("senderCustomer", true);


        LookupOperation lookupSenderImage = LookupOperation.newLookup()
                .from("userimage")
                .localField("senderCustomer.userId")
                .foreignField("userId")
                .as("image");

        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindSenderImage = Aggregation.unwind("senderImage", true);


        // 2. Lookup merchant
        LookupOperation lookupMerchant = LookupOperation.newLookup()
                .from("merchantDetails")
                .localField("merchantId")
                .foreignField("_id")
                .as("merchant");

        // 4. Unwind user (optional, if you need user filtering)
        UnwindOperation unwindMerchant = Aggregation.unwind("merchant", true);

        // 5. Match (optional filter by user or product)
        MatchOperation match = getMatch(id, name, fromDate, toDate, customerDetails.get().getId(), amount);

        System.out.println("Match==="+match);
        // 6. Group by category
          /*  GroupOperation group = Aggregation.group("product.category")
                    .sum("amount").as("totalAmount")
                    .count().as("orderCount"); */

        // 7. Project final fields
        ProjectionOperation project = Aggregation.project()
                .and("customerId").as("customerId")
                .and("customer.userId").as("customerUserid")
                .and("customer.name").as("customername")
                .and("customer.kudaAccountNumber").as("kudaAccountNumber")
                .and("image.image").as("customerImage")
                .and("receiveCustomerId").as("receiveCustomerId")
                .and("receiveCustomer.userId").as("receiveCustomerUserid")
                .and("receiveCustomer.name").as("receiveCustomerName")
                .and("receiveImage.image").as("receiveCustomerImage")
                .and("senderCustomerId").as("senderCustomerId")
                .and("senderCustomer.userId").as("senderCustomerUserid")
                .and("senderCustomer.name").as("senderCustomerName")
                .and("senderImage.image").as("senderCustomerImage")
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
                    lookupReceiveCustomer,
                    lookupReceiveImage,
                    lookupSenderCustomer,
                    lookupSenderImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindReceiveCustomer,
                    unwindReceiveImage,
                    unwindSenderCustomer,
                    unwindSenderImage,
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
                    lookupReceiveCustomer,
                    lookupReceiveImage,
                    lookupSenderCustomer,
                    lookupSenderImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindReceiveCustomer,
                    unwindReceiveImage,
                    unwindSenderCustomer,
                    unwindSenderImage,
                    unwindMerchant,

                    project,
                    sort,
                    skipOp,
                    limitOp
            );
        }

        // Execute
        AggregationResults<MerchantTransaction> results = mongoTemplate.aggregate(
                aggregation, "customer_wallet_ledger", MerchantTransaction.class);

        List<MerchantTransaction> list = results.getMappedResults();

        // Get total count (repeat aggregation up to group)
        Aggregation countAgg = null;
        if (match != null) {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupReceiveCustomer,
                    lookupReceiveImage,
                    lookupSenderCustomer,
                    lookupSenderImage,
                    lookupMerchant,

                    unwindCustomer,
                    unwindImage,
                    unwindReceiveCustomer,
                    unwindReceiveImage,
                    unwindSenderCustomer,
                    unwindSenderImage,
                    unwindMerchant,
                    match
            );
        } else {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupReceiveCustomer,
                    lookupReceiveImage,
                    lookupSenderCustomer,
                    lookupSenderImage,
                    lookupMerchant,

                    unwindCustomer,
                    unwindImage,
                    unwindReceiveCustomer,
                    unwindReceiveImage,
                    unwindSenderCustomer,
                    unwindSenderImage,
                    unwindMerchant

            );
        }

        long total = mongoTemplate.aggregate(countAgg, "customer_wallet_ledger", Document.class)
                .getMappedResults().size();


        int pages = getPages(pageable.getPageSize(), total);
        int currentPage = pageable.getPageNumber();

        if (!list.isEmpty()) {

            List<CustomerTransactionResponse> result = list.stream().map(data -> {

                CustomerTransactionResponse transactionResponse = new CustomerTransactionResponse(data);
                if (transactionResponse.getCustomerImageURl() != null) {
                    transactionResponse.setCustomerImageURl(s3Utill.getImageUrl(transactionResponse.getCustomerImageURl()));
                }
                if (transactionResponse.getMerchantImageURl() != null) {
                    transactionResponse.setMerchantImageURl(s3Utill.getImageUrl(transactionResponse.getMerchantImageURl()));
                }
                if(transactionResponse.getReceiveCustomerUserid() != null){
                    Optional<UserImage> userImage = userImageRepository.findByUserId(transactionResponse.getReceiveCustomerUserid());
                    if(userImage.isPresent()){
                        transactionResponse.setReceiveCustomerImageURl(s3Utill.getImageUrl(userImage.get().getImage()));
                    }
                }
                if(transactionResponse.getSenderCustomerUserid() != null){
                    Optional<UserImage> userImage = userImageRepository.findByUserId(transactionResponse.getSenderCustomerUserid());
                    if(userImage.isPresent()){
                        transactionResponse.setSenderCustomerImageURl(s3Utill.getImageUrl(userImage.get().getImage()));
                    }
                }

                return transactionResponse;
            }).collect(Collectors.toList());

            PageDataDto<CustomerTransactionResponse> pageData = new PageDataDto(pages, list.size(), currentPage, result);
            return new ResponseEntity<PageDataDto<CustomerTransactionResponse>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<PageDataDto<MerchantTransaction>>(HttpStatus.NOT_FOUND);
        }
    }


    public ResponseEntity<?> allWebCustomerTransactionList(String merchantName, String customerName, String customerId, String fromDate, String toDate, Pageable pageable) {


        // 1. Lookup customers
        LookupOperation lookupCustomer = LookupOperation.newLookup()
                .from("customerDetails")
                .localField("customerId")
                .foreignField("_id")
                .as("customer");
        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindCustomer = Aggregation.unwind("customer", true);

        LookupOperation lookupUserImage = LookupOperation.newLookup()
                .from("userimage")
                .localField("customer.userId")
                .foreignField("userId")
                .as("image");

        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindImage = Aggregation.unwind("image", true);

        // 2. Lookup merchant
        LookupOperation lookupMerchant = LookupOperation.newLookup()
                .from("merchantDetails")
                .localField("merchantId")
                .foreignField("_id")
                .as("merchant");

        // 4. Unwind user (optional, if you need user filtering)
        UnwindOperation unwindMerchant = Aggregation.unwind("merchant", true);
        // 3. Lookup customers
        LookupOperation lookupReceiveCustomer = LookupOperation.newLookup()
                .from("customerDetails")
                .localField("receiveCustomerId")
                .foreignField("_id")
                .as("receiveCustomer");

        // 4. Unwind user (optional, if you need user filtering)
        UnwindOperation unwindReceiveCustomer = Aggregation.unwind("receiveCustomer", true);


        // 5. Match (optional filter by user or product)
        MatchOperation match = getMatch(customerName, merchantName, fromDate, toDate, customerId);


        // 6. Group by category
          /*  GroupOperation group = Aggregation.group("product.category")
                    .sum("amount").as("totalAmount")
                    .count().as("orderCount"); */

        // 7. Project final fields
        ProjectionOperation project = Aggregation.project()
                .and("customerId").as("customerId")
                .and("customer.userId").as("customerUserid")
                .and("customer.name").as("customername")
                .and("image.image").as("customerImage")
                .and("receiveCustomerId").as("receiveCustomerId")
                .and("receiveCustomer.userId").as("receiveCustomerUserid")
                .and("receiveCustomer.name").as("receiveCustomername")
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
                    lookupUserImage,
                    lookupReceiveCustomer,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindReceiveCustomer,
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
                    lookupReceiveCustomer,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindReceiveCustomer,
                    unwindMerchant,

                    project,
                    sort,
                    skipOp,
                    limitOp
            );
        }

        // Execute
        AggregationResults<MerchantTransaction> results = mongoTemplate.aggregate(
                aggregation, "customer_wallet_ledger", MerchantTransaction.class);

        List<MerchantTransaction> list = results.getMappedResults();

        // Get total count (repeat aggregation up to group)
        Aggregation countAgg = null;
        if (match != null) {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupReceiveCustomer,
                    lookupMerchant,

                    unwindCustomer,
                    unwindImage,
                    unwindReceiveCustomer,
                    unwindMerchant,
                    match
            );
        } else {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupReceiveCustomer,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindReceiveCustomer,
                    unwindMerchant

            );
        }

        long total = mongoTemplate.aggregate(countAgg, "customer_wallet_ledger", Document.class)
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


    private MatchOperation getMatch(String customerName, String merchantName, String startDate, String endDate, String customerId) {
        MatchOperation match = null;
        Date fromDate = null;
        Date toDate = null;
        /*if (startDate != null) {
            fromDate = dateUtill.getStringTODateWkWithStartTime(startDate);
        }

        if (endDate != null) {
            toDate = dateUtill.getStringTODateWkWithStartTime(endDate);
        }*/
        if(startDate != null) {
            LocalDate localDateFrom = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime startOfDayUTC = localDateFrom.atStartOfDay(ZoneOffset.UTC);
            fromDate = Date.from(startOfDayUTC.toInstant());
        }
        if(endDate != null) {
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

        if (customerId != null && !customerId.isEmpty()) {
            andCriteria.add(Criteria.where("customerId").is(customerId));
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


    private MatchOperation getMatch(String id, String name, String startDate, String endDate, String customerId, Double amount) {
        MatchOperation match = null;
        Date fromDate = null;
        Date toDate = null;
       /* if (startDate != null) {
            fromDate = dateUtill.getStringTODateWkWithStartTime(startDate);
        }

        if (endDate != null) {
            toDate = dateUtill.getStringTODateWkWithStartTime(endDate);
        }*/

        if(startDate != null) {
            LocalDate localDateFrom = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime startOfDayUTC = localDateFrom.atStartOfDay(ZoneOffset.UTC);
            fromDate = Date.from(startOfDayUTC.toInstant());
        }
        if(endDate != null) {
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
                    Criteria.where("customer.name").regex(name, "i"),
                    Criteria.where("receiveCustomer.name").regex(name, "i"),
                    Criteria.where("receiveCustomer.name").regex(name, "i")
            ));
        }

        if (id != null && !id.isEmpty()) {
            andCriteria.add(  new Criteria().orOperator(
                            Criteria.where("merchantId").is(id),
                            Criteria.where("senderCustomerId").is(id),
                            Criteria.where("receiveCustomerId").is(id)

                    )
            );
        }

        if (customerId != null && !customerId.isEmpty()) {
            andCriteria.add(Criteria.where("customerId").is(customerId));
        }

        if (fromDate != null) {
            andCriteria.add(Criteria.where("createdDt").gte(fromDate));
        }

        if (toDate != null) {
            andCriteria.add(Criteria.where("createdDt").lte(toDate));
        }

        if (amount != null) {
            andCriteria.add(new Criteria().orOperator(
                    Criteria.where("trn_in_amount").in(amount),
                    Criteria.where("trn_out_amount").in(amount)
            ));
        }

        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));
            match = new MatchOperation(criteria);
        }
        return match;
    }
}
