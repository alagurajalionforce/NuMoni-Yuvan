package com.nuMoni.controller;

import com.nuMoni.dao.UserRepository;
import com.nuMoni.model.User;
import com.nuMoni.services.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/app/")
@Tag(name = "WebController", description = "numoni web related operation")
public class WebController {


    @Autowired
    InvoiceService invoiceService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    WalletService walletService;

    @Autowired
    AuditService auditService;

    @Autowired
    DashboardService dashboardService;


    @GetMapping("/web/allAuthUserList")
    public ResponseEntity allAuthUserList(@RequestParam(value = "userType", required = false) String userType,
                                          @RequestParam(value = "name", required = false) String name,
                                          @RequestParam(value = "email", required = false) String email) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userService.allAuthUserList(userType, name, email);
    }


    @GetMapping("/web/customerList")
    public ResponseEntity customerList(@RequestParam(value = "customerName", required = false) String customerName, Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userService.allCustomerList(customerName, userDetails.getUsername(), pageable);
    }

    @GetMapping("/web/getMerchantDetail")
    public ResponseEntity<?> getMerchantDetail(@RequestParam(required = false) String merchantId) {
        return ResponseEntity.ok(userService.getMerchantDetails(merchantId));
    }

    @GetMapping("/web/customer/allTransactionList")
    public ResponseEntity webAllCustomerTransactionList(@RequestParam(value = "merchantName", required = false) String merchantName,
                                                @RequestParam(value = "customerId", required = false) String customerId,
                                                @RequestParam(value = "customername", required = false) String customername,
                                                @RequestParam(value = "fromDate", required = false) String fromDate,
                                                @RequestParam(value = "toDate", required = false) String toDate, Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return walletService.allWebCustomerTransactionList(merchantName, customername, customerId , fromDate, toDate, pageable);
    }


    @GetMapping("/web/allMerchantList")
    public ResponseEntity allMerchantList(@RequestParam(value = "merchantName", required = false) String merchantName, Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUserName(userDetails.getUsername());
        if(user.isPresent() && user.get().getUserType().equalsIgnoreCase("NUMONI")){
            return userService.allMerchantList(merchantName, userDetails.getUsername(), pageable);
        }else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }


    @GetMapping("/web/merchant/allTransactionList")
    public ResponseEntity webAllTransactionList(@RequestParam(value = "merchantName", required = false) String merchantName,
                                                @RequestParam(value = "merchantId", required = false) String merchantId,
                                                @RequestParam(value = "customername", required = false) String customername,
                                                @RequestParam(value = "fromDate", required = false) String fromDate,
                                                @RequestParam(value = "toDate", required = false) String toDate,
                                                Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return invoiceService.webAllTransactionList(merchantName, merchantId , customername, fromDate, toDate , pageable);
    }


    @GetMapping("/web/transactionDetails")
    public ResponseEntity transactionDetails(@RequestParam(value = "transactionId", required = false) String transactionId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(invoiceService.getTransactionDetails(transactionId));
    }


    // AuditTrail

    @GetMapping("/web/auditTrailList")
    public ResponseEntity auditTrailList(@RequestParam(value = "userName", required = false) String userName,
                                                @RequestParam(value = "action", required = false) String action,
                                                @RequestParam(value = "fromDate", required = false) String fromDate,
                                                @RequestParam(value = "toDate", required = false) String toDate,
                                                Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return auditService.auditTrailList(userName , action, fromDate, toDate , pageable);
    }




    //dashboard
    // AuditTrail

    @GetMapping("/web/dashboard")
    public ResponseEntity dashboard(@RequestParam(value = "fromDate", required = false) String fromDate,
                                    @RequestParam(value = "toDate", required = false) String toDate,
                                         Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return dashboardService.dashboard(fromDate,  toDate );
    }




}
