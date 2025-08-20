package com.nuMoni.controller;

import com.nuMoni.dao.UserRepository;
import com.nuMoni.dto.SupportTicketDTO;

import com.nuMoni.model.Status;
import com.nuMoni.model.SupportTicketType;
import com.nuMoni.services.AuditService;
import com.nuMoni.services.SupportTicketService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/app/")
@Tag(name = "SupportTicketController", description = "all support related operation")
public class SupportTicketController {

    @Autowired
    UserRepository userRepository;


    @Autowired
    SupportTicketService supportTicketService;

    @PostMapping("/saveTicketType")
    public ResponseEntity<?> saveTicketType(@RequestBody SupportTicketType type) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return supportTicketService.saveTicketType(type);
    }


    @GetMapping("/ticketTypeList")
    public ResponseEntity<?> ticketTypeList(@RequestParam(value = "type") String type) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return supportTicketService.getTicketTypeList(type);
    }

    @PostMapping("/supportTicket")
    public ResponseEntity<SupportTicketDTO> createSupportTicket(@RequestBody SupportTicketDTO supportTicketDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        SupportTicketDTO supportTicket = supportTicketService.createSupportTicket(supportTicketDTO, userDetails.getUsername());
        return ResponseEntity.ok(supportTicket);
    }

    @PutMapping("/supportTicket")
    public ResponseEntity<SupportTicketDTO> updateSupportTicket(@RequestBody SupportTicketDTO supportTicketDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        SupportTicketDTO supportTicket = supportTicketService.updateSupportTicket(supportTicketDTO, userDetails.getUsername());
        return ResponseEntity.ok(supportTicket);
    }

    @GetMapping("/supportTicket/{ticketId}")
    public ResponseEntity<?> updateSupportTicket(@PathVariable String ticketId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return supportTicketService.getSupportTicket(ticketId , userDetails.getUsername());
    }

    @DeleteMapping("/supportTicket/{ticketId}")
    public ResponseEntity<?> deleteSupportTicket(@PathVariable String ticketId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
         supportTicketService.deleteSupportTicket(ticketId , userDetails.getUsername());
        return new ResponseEntity<Status>(new Status("200", "SuccessFully deleted"), HttpStatus.OK);
    }

    @GetMapping("/supportTicketList")
    public ResponseEntity<?> updateSupportTicket(@RequestParam(value = "status",required = false) String status,
                                                 @RequestParam(value = "empName",required = false) String empName,
                                                 @RequestParam(value = "userType",required = false) String userType,
                                                 @RequestParam(value = "userId",required = false) String userId,
                                                 @RequestParam(value = "createdDate",required = false) String createdDate,
                                                 @RequestParam(value = "closingDate",required = false) String closingDate, Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return supportTicketService.getSupportTicketList(pageable ,  userDetails.getUsername() , status, empName, userType, userId , createdDate , closingDate);
    }



}
