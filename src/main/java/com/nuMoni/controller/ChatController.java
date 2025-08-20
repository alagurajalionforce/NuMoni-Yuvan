package com.nuMoni.controller;



import com.nuMoni.model.Status;
import com.nuMoni.payload.request.ChatConfigRequest;
import com.nuMoni.payload.request.ChatRequest;
import com.nuMoni.services.ChatService;
import com.nuMoni.services.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Optional;

@RestController
@RequestMapping("/api/app/")
@Tag(name = "ChatController", description = "chat operation")
public class ChatController {


    @Autowired
    UserService userService;


    @Autowired
    ChatService chatService;


    @PostMapping("/chatConfig")
    public ResponseEntity<?> chatConfig(@Valid @RequestBody ChatConfigRequest chatConfigRequest) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Boolean changeRequest = chatService.chatConfig(chatConfigRequest, userDetails.getUsername());

        if (changeRequest) {
            return ResponseEntity.ok(new Status("200", "Successfully chat notification saved!!!"));
        } else {
            return new ResponseEntity<>(new Status("400", "Successfully chat notification saved!!!"), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/chatConfigList")
    public ResponseEntity<?> chatConfigList() throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return new ResponseEntity(chatService.chatConfigList(userDetails.getUsername()), HttpStatus.OK);
    }

    @GetMapping("/chatConfig/{id}")
    public ResponseEntity<?> chatConfig(@PathVariable("id") String id) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return new ResponseEntity(chatService.chatConfig(id), HttpStatus.OK);
    }

    @PostMapping("/customer/chat")
    public ResponseEntity<?> customerChat(@Valid @RequestBody ChatRequest chatRequest) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Boolean changeRequest = chatService.customerChat(chatRequest, userDetails.getUsername());

        if (changeRequest) {
            return ResponseEntity.ok(new Status("Sent Successfully"));
        } else {
            return new ResponseEntity<>(new Status("Not sent!!!!"), HttpStatus.BAD_REQUEST);
        }

    }

    @PostMapping("/merchant/chat")
    public ResponseEntity<?> merchantChat(@Valid @RequestBody ChatRequest chatRequest) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Boolean changeRequest = chatService.merchantChat(chatRequest, userDetails.getUsername());

        if (changeRequest) {
            return ResponseEntity.ok(new Status("Sent Successfully"));
        } else {
            return new ResponseEntity<>(new Status("Not sent!!!!"), HttpStatus.BAD_REQUEST);
        }

    }


    @GetMapping("/merchant/chatCustomerList")
    public ResponseEntity<?> merchantChatList(@RequestParam("merchantId") String merchantId,
                                              @RequestParam(value = "customerName", required = false) String customerName ,
                                              Pageable pageable ) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return chatService.merchantChatCustomerList(merchantId, customerName, userDetails.getUsername() , pageable);
    }


    @GetMapping("/customer/chatMerchantList")
    public ResponseEntity<?> chatMerchantList(@RequestParam("customerId") String customerId,
                                              @RequestParam(value = "merchantName", required = false) String merchantName, Pageable pageable) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return chatService.cutomerChatMerchantList(customerId, merchantName, userDetails.getUsername(), pageable);
    }


    @GetMapping("/chatDetails")
    public ResponseEntity<?> chatDetails(@RequestParam("merchantId") String merchantId, @RequestParam("customerId") String customerId, @RequestParam("type") String type) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(chatService.chatDetails(merchantId, customerId, type , userDetails.getUsername()));
    }


    @GetMapping("/update_delivery")
    public ResponseEntity<?> update_delivery(@RequestParam("chatId") String chatId) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        chatService.update_delivery(chatId, userDetails.getUsername());
        return ResponseEntity.ok(new Status("200", "SuccessFully deliveried!!!"));
    }

    @GetMapping("/read_chat")
    public ResponseEntity<?> read_chat(@RequestParam("chatId") String chatId) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        chatService.read_chat(chatId, userDetails.getUsername());
        return ResponseEntity.ok(new Status("200", "SuccessFully readed!!!"));
    }


    @PostMapping("/clearChat")
    public ResponseEntity<?> clearChat(@RequestParam("type")String type ,
                                       @RequestParam ("merchantId") String merchantId ,
                                       @RequestParam ("customerId") String customerId ) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
         chatService.clearChat(type, merchantId, customerId);
        return ResponseEntity.ok(new Status("200", "chat cleared successfully!!!"));

    }


}
