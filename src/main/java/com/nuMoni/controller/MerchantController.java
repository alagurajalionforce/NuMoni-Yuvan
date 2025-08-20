package com.nuMoni.controller;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.zxing.WriterException;
import com.nuMoni.model.*;
import com.nuMoni.payload.request.*;
import com.nuMoni.services.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/app")
@Tag(name = "MerchantController", description = "merchant related operation")
public class MerchantController {


    @Autowired
    private ReviewService reviewService;

    @Autowired
    private UserService userService;

    @Autowired
    private DealService dealService;

    @Autowired
    FileStorageService fileStorageService;

    @Autowired
    QRCodeReaderService qrCodeReaderService;

    @Autowired
    InvoiceService invoiceService;





    @PostMapping("/location")
    public ResponseEntity addLocation(@RequestBody MerchantLocation location) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.addLocation(location, userDetails.getUsername());
        return ResponseEntity.ok(new Status("Location added successfully"));
    }

    @PostMapping("/websiteAndSocialMedias")
    public ResponseEntity websiteAndSocialMedia(@RequestBody WebSiteAndSocialMedias webSiteAndSocialMedias) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.webSiteAndSocialMedias(webSiteAndSocialMedias, userDetails.getUsername());
        return ResponseEntity.ok(new Status("WebSiteAndSocialMedias added successfully"));
    }


    @PostMapping("/businessInformation")
    public ResponseEntity businessInformation(@RequestBody BusinessRequest businessRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.businessInformation(businessRequest, userDetails.getUsername());
        return ResponseEntity.ok(new Status("BusinessRequest added successfully"));
    }

    @PostMapping("/bankInformation")
    public ResponseEntity bankInformation(@RequestBody BankRequest bankRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.bankInformation(bankRequest, userDetails.getUsername());
        return ResponseEntity.ok(new Status("Bank Information updated successfully"));
    }

    @PostMapping("/updateCategory")
    public ResponseEntity updateCategory(@RequestBody CategoryRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.updateCategory(request, userDetails.getUsername());
        return ResponseEntity.ok(new Status("Category added successfully"));
    }

    @PostMapping("/personalInformation")
    public ResponseEntity personalInformation(@RequestBody PersonalInformationRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.personalInformation(request, userDetails.getUsername());
        return ResponseEntity.ok(new Status("personal information added successfully"));
    }


    @PostMapping(value = "/updateProfileImage")
    public ResponseEntity<?> updateProfileImage(@RequestBody BusinessRequest request) throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.updateProfileImage(request, userDetails.getUsername());
        return ResponseEntity.ok(new Status("Business Image Updated successfully"));
    }


    @PutMapping("/updateStatus/{merchantId}")
    public ResponseEntity updateStatus(@PathVariable("merchantId") String merchantId, @RequestParam("status") String status) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.updateStatus(merchantId, status, userDetails.getUsername());
        return ResponseEntity.ok(new Status("200", "Status Updated successfully"));
    }


    // Deals

    @PostMapping("/deals")
    public ResponseEntity createDeals(@RequestBody DealRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        dealService.deal(request, userDetails.getUsername());
        return ResponseEntity.ok(new Status("Deal created successfully"));
    }


    @PutMapping("/deals")
    public ResponseEntity deals(@RequestBody DealRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        dealService.updateDeal(request, userDetails.getUsername());
        return ResponseEntity.ok(new Status("Deal updated successfully"));
    }


    @GetMapping("/deals")
    public ResponseEntity deals(@RequestParam("dealId") String dealId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(dealService.deal(dealId, userDetails.getUsername()));
    }

    @GetMapping("/dealsList")
    public ResponseEntity dealsList(@RequestParam(value = "dealName", required = false) String dealName,
                                    @RequestParam(value = "merchantId", required = false) String merchantId,
                                    @RequestParam(value = "startDate", required = false) String startDate,
                                    @RequestParam(value = "endDate", required = false) String endDate,
                                    Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return dealService.dealsList(userDetails.getUsername(), merchantId, dealName, startDate, endDate , pageable);
    }

    @DeleteMapping("/deleteDeals")
    public ResponseEntity<?> deleteDeals(@RequestParam("dealId") String dealId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        dealService.deleteDeal(dealId, userDetails.getUsername());
        return new ResponseEntity<String>("Deleted Successfully", HttpStatus.OK);
    }


    @DeleteMapping("/deleteDealsImages")
    public ResponseEntity<?> deleteDeals(@RequestBody List<DealImage> dealImages) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        dealService.deleteDealImages(dealImages, userDetails.getUsername());
        return new ResponseEntity<String>("Deleted Successfully", HttpStatus.OK);
    }


    @PostMapping(value = "/uploadDealsFile", consumes = "multipart/form-data")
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


    @GetMapping("/{merchantId}/reviews")
    public ResponseEntity<?> getReviewsByMerchantId(@PathVariable String merchantId, Pageable pageable) {
        return reviewService.getReviewsByMerchantId(merchantId, pageable);
    }


    @GetMapping("/reviews")
    public ResponseEntity<List<Review>> getReviews() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        List<Review> reviews = reviewService.getReviewsByMerchantId(userDetails.getUsername());
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/review-stats")
    public ResponseEntity<Map<String, Object>> getReviewStats() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        List<Review> reviews = reviewService.getReviewsByMerchantId(userDetails.getUsername());

        double averageRating = reviews.isEmpty() ?
                0.0 :
                reviews.stream().mapToDouble(Review::getRating).average().orElse(0.0);

        BigDecimal bd = new BigDecimal(averageRating);
        bd = bd.setScale(1, RoundingMode.HALF_UP);
        averageRating = bd.doubleValue();
        long numberOfReviews = reviews.size();

        Map<String, Object> reviewStats = new HashMap<>();
        reviewStats.put("averageRating", averageRating);
        reviewStats.put("numberOfReviews", numberOfReviews);

        return ResponseEntity.ok(reviewStats);
    }

    @GetMapping(value = "/file")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> downloadFile(@RequestParam("fileName") String fileName, HttpServletResponse response)
            throws IOException {
        File file = fileStorageService.downloadFile(fileName, response);
        if (file != null) {
            response.setHeader("Content-Type", "application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
            return new ResponseEntity<>(new InputStreamResource(FileUtils.openInputStream(file)), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping(value = "/qrCode")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> downloadQrCode(HttpServletResponse response)
            throws IOException, WriterException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String file = qrCodeReaderService.downloadFile(userDetails.getUsername(), response);
        if (file != null) {
            /*response.setHeader("Content-Type", "application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
            return new ResponseEntity<>(new InputStreamResource(FileUtils.openInputStream(file)), HttpStatus.OK); */
            return  ResponseEntity.ok(file);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @GetMapping("/merchant/customerList")
    public ResponseEntity customerList(@RequestParam(value = "customerName",required = false) String customerName, Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userService.merchantCustomerList(userDetails.getUsername(), customerName, pageable);
    }




    @GetMapping("/merchant/allTransactionList")
    public ResponseEntity allTransactionList(@RequestParam(value = "name", required = false) String name,
                                             @RequestParam(value = "id", required = false) String id,
                                             @RequestParam(value = "fromDate", required = false) String fromDate,
                                             @RequestParam(value = "toDate", required = false) String toDate, Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return invoiceService.allTransactionList(userDetails.getUsername(), id, name, fromDate , toDate, pageable );
    }








}
