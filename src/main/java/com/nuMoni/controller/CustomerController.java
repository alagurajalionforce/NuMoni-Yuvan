package com.nuMoni.controller;


import java.io.IOException;
import java.util.Objects;
import java.util.Optional;


import com.google.zxing.WriterException;
import com.nuMoni.dto.CustomerFavouriteResponse;
import com.nuMoni.dto.CustomerImageRequest;
import com.nuMoni.model.CustomerLocation;
import com.nuMoni.model.Review;
import com.nuMoni.model.User;
import com.nuMoni.payload.request.*;
import com.nuMoni.payload.response.*;
import com.nuMoni.services.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.nuMoni.model.Status;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/app/")
@Tag(name = "CustomerController", description = "customer related operation")
public class CustomerController {

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    UserService userService;

    @Autowired
    MongoTemplate mongoTemplate;

    @Autowired
    FileStorageService fileStorageService;

    @Autowired
    DealService dealService;

    @Autowired
    InvoiceService invoiceService;

    @Autowired
    WalletService walletService;

    @Autowired
    QRCodeReaderService qrCodeReaderService;

    @Autowired
    CustomerFavouriteService customerFavouriteService;

    @Autowired
    ReviewService reviewService;

    @Autowired
    ReferService referService;

    @PostMapping("/userProfile/changePhoneNumber")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> changePhoneNumber(@Valid @RequestBody ChangePhoneNumberRequest changePhoneNumberRequest) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Boolean changeRequest = userService.changePhoneNumber(userDetails.getUsername(), changePhoneNumberRequest.getPhoneNumber());

        if (changeRequest) {
            return ResponseEntity.ok(new Status("Successfully Changed Phone number"));
        } else {
            return new ResponseEntity<>(new Status("Phone number already Exist"), HttpStatus.BAD_REQUEST);
        }

    }



    @PostMapping("/customerlocation")
    public ResponseEntity addLocation(@RequestBody CustomerLocation location) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.addCustomerLocation(location, userDetails.getUsername());
        return ResponseEntity.ok(new Status("Location added successfully"));
    }


    @PostMapping(value = "/uploadProfileImage", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        if (file != null) {
            return new ResponseEntity<>(userService.uploadtoS3(file), HttpStatus.OK);
        } else {
            return new ResponseEntity<String>("Not a valid file", HttpStatus.OK);
        }
    }


    @PostMapping(value = "/customer/updateProfileImage")
    public ResponseEntity<?> updateProfileImage(@RequestBody CustomerImageRequest request) throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.updateProfileImage(request, userDetails.getUsername());
        return ResponseEntity.ok(new Status("customerProfile updated!!!"));
    }

    @PostMapping("/customerPersonalInformation")
    public ResponseEntity personalInformation(@RequestBody PersonalInformationRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.customerPersonalInformation(request, userDetails.getUsername());
        return ResponseEntity.ok(new Status("customer personal information added successfully"));
    }

    @GetMapping("/customerList")
    public ResponseEntity customerList(@RequestParam(value = "customerName", required = false) String customerName, Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userService.allCustomerList(customerName, userDetails.getUsername(), pageable);
    }


    @GetMapping("/customerDetails")
    public ResponseEntity customerDetails(@RequestParam("customerId") String customerId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(userService.customerDetails(customerId));
    }

    @GetMapping("/merchantListByCustomer")
    public ResponseEntity merchantList(@RequestParam(value = "merchantName", required = false) String merchantName, Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(userService.merchantList(userDetails.getUsername(), merchantName, pageable));
    }

    @GetMapping("/merchantDetailsByCustomer")
    public ResponseEntity merchantDetailsByCustomer(@RequestParam("merchantId") String merchantId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(userService.getMerchantDetails(merchantId));
    }

    @GetMapping("/customer")
    public ResponseEntity customer(@RequestParam("customerId") String customerId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userService.customerDetailsWithUniqueId(customerId);
    }


    @GetMapping("/allDealListByCustomer")
    public ResponseEntity<?> allDealListByCustomer(@RequestParam (required = false) String fromDate,
                                                   @RequestParam (required = false) String toDate,
                                                   @RequestParam (required = false) String category,
                                                   @RequestParam (required = false) String search,
                                                   Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        try {
            return dealService.dealsListByCustomer(fromDate, toDate, category , userDetails.getUsername(), search , pageable);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }


    @PostMapping("/addMoney")
    public ResponseEntity<?> addMoney(@Valid @RequestBody AddMoneyRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        AddMoneyResponse response = walletService.addMoney(request, userDetails.getUsername());
        if (response.isStatus()) {
            return ResponseEntity.ok(response);
        } else {
            return new ResponseEntity<>(new Status("make Order Payment failed"), HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/shareMoney")
    public ResponseEntity<?> shareMoney(@Valid @RequestBody ShareMoneyRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return walletService.shareMoney(request, userDetails.getUsername());
    }


    @PostMapping("/makePayment")
    public ResponseEntity<?> makePayment(@Valid @RequestBody InvoiceRequest invoiceRequest) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return invoiceService.makePaymentOrder(invoiceRequest, userDetails.getUsername());
    }


    @GetMapping("/customer/allTransactionList")
    public ResponseEntity allTransactionList(@RequestParam(value = "name", required = false) String name,
                                             @RequestParam(value = "fromDate", required = false) String fromDate,
                                             @RequestParam(value = "toDate", required = false) String toDate,
                                             @RequestParam(value = "amount", required = false) Double amount,
                                             @RequestParam(value = "id", required = false) String id,
                                              Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return walletService.allCustomerTransactionList(userDetails.getUsername(), name, fromDate, toDate, amount, id, pageable);
    }







    @DeleteMapping("/deleteAccount")
    public ResponseEntity<?> deleteAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.deleteAccount(userDetails.getUsername());
        return new ResponseEntity<>(new Status("Account Deleted"), HttpStatus.OK);
    }


    @GetMapping(value = "/customer/qrCode")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> downloadQrCode(HttpServletResponse response)
            throws IOException, WriterException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String file = qrCodeReaderService.customerQrDownloadFile(userDetails.getUsername(), response);
        if (file != null) {
            /*response.setHeader("Content-Type", "application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
            return new ResponseEntity<>(new InputStreamResource(FileUtils.openInputStream(file)), HttpStatus.OK); */
            return  ResponseEntity.ok(file);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    // create Favorite

    @PostMapping("/createFavourite")
    public ResponseEntity<?> createFavourite(@RequestBody CreateFavouriteRequest favouriteRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        customerFavouriteService.createCustomerFavorite(favouriteRequest, userDetails.getUsername());
        return new ResponseEntity<Status>(new Status("200", "Customer Favourite created SuccessFully!!!"), HttpStatus.OK);
    }

    @PutMapping("/updateFavourite")
    public ResponseEntity<?> updateFavourite(@RequestBody CreateFavouriteRequest favouriteRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        customerFavouriteService.createCustomerFavorite(favouriteRequest, userDetails.getUsername());
        return new ResponseEntity<Status>(new Status("200", "Customer Favourite updated SuccessFully!!!"), HttpStatus.OK);
    }

    @PutMapping("/getFavourite")
    public ResponseEntity<?> getFavourite(@RequestParam("id") String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return new ResponseEntity<CustomerFavouriteResponse>(customerFavouriteService.getFavourite(id), HttpStatus.OK);
    }


    @GetMapping("/getFavouriteList")
    public ResponseEntity<?> getFavouriteList(@RequestParam(value = "category", required = false) String category, Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return customerFavouriteService.getFavouriteList(category, userDetails.getUsername(), pageable);
    }


    @DeleteMapping("/deleteFavourite")
    public ResponseEntity<?> deleteFavourite(@RequestParam("id") String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        customerFavouriteService.deleteFavourite(id);
        return new ResponseEntity<Status>(new Status("200", "Customer Favourite deleted SuccessFully!!!"), HttpStatus.OK);
    }

    @GetMapping("/merchantByCustomer")
    public ResponseEntity merchantByCustomer(@RequestParam("merchantUniqueId") String merchantUniqueId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(userService.merchantByCustomer(merchantUniqueId));
    }


    @PostMapping("/reviews")
    public ResponseEntity<Review> addReview(@RequestBody Review review) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Review addedReview = reviewService.addReview(review, userDetails.getUsername());
        return ResponseEntity.ok(addedReview);
    }


    @GetMapping("/customer/getMerchantDetail")
    public ResponseEntity<?> getMerchantDetail( @RequestParam("merchantId") String merchantId) {
        return ResponseEntity.ok(userService.getCustomerMerchantDetails(merchantId));
    }

    @PostMapping("/refer")
    public ResponseEntity<?> refer(@RequestBody ReferRequest key) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return referService.refer(key, userDetails.getUsername());
    }





}
