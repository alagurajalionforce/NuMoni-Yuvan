package com.nuMoni.controller;


import com.nuMoni.model.Notification;
import com.nuMoni.services.NotificationService;
import com.nuMoni.services.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.nuMoni.model.Status;

import java.util.List;

@RestController
@RequestMapping("/api/app/notifications")
@Tag(name = "NotificationController", description = "all notification related operation")
public class NotificationController {


    @Autowired
    private NotificationService notificationService;


    @Autowired
    private UserService userService;


    @PutMapping("/enableMerchantNotification")
    public ResponseEntity<?> enableNotification(@RequestParam("enable") boolean enable) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.enableMerchantNotification(enable, userDetails.getUsername());
        if (enable) {
            return ResponseEntity.ok(new Status("Notification enable successfully"));
        } else {
            return ResponseEntity.ok(new Status("Notification disable successfully"));
        }
    }

    @PutMapping("/enableCustomerNotification")
    public ResponseEntity<?> enableCustomerNotification(@RequestParam("enable") boolean enable) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        userService.enableCustomerNotification(enable, userDetails.getUsername());
        if (enable) {
            return new ResponseEntity<>(new Status("200","Notification enable successfully"), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(new Status("200", "Notification disable successfully"), HttpStatus.OK);
        }
    }


    @GetMapping
    public ResponseEntity<List<Notification>> getUserNotifications() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        List<Notification> notifications = notificationService.getUserNotifications(userDetails.getUsername(), false);
        return ResponseEntity.ok(notifications);
    }

    @PostMapping
    public ResponseEntity<Notification> createNotification(@RequestBody Notification notification) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Notification createdNotification = notificationService.createNotification(notification, userDetails.getUsername());
        return ResponseEntity.ok(createdNotification);
    }

    @PostMapping("/create-for-all-users")
    public ResponseEntity<Notification> createNotificationForAllUsers(@RequestBody Notification notification) {
        Notification createdNotification = notificationService.createNotificationForAllUsers(notification);
        return ResponseEntity.ok(createdNotification);
    }

    @PutMapping("/mark-as-read/{notificationId}")
    public ResponseEntity<String> markNotificationAsRead(@PathVariable String notificationId) {
        notificationService.markNotificationAsRead(notificationId);
        return ResponseEntity.ok("Notification marked as read");
    }

    @PutMapping("/mark-as-read")
    public ResponseEntity<String> markNotification() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        notificationService.markNotification(userDetails.getUsername());
        return ResponseEntity.ok("Notification marked as read");
    }





}
