package com.nuMoni.controller;

import com.nuMoni.dao.UserRepository;
import com.nuMoni.model.Category;
import com.nuMoni.model.Status;
import com.nuMoni.model.User;
import com.nuMoni.payload.request.PasswordRequest;
import com.nuMoni.services.*;
import com.nuMoni.utils.DateUtill;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/app")
@Tag(name = "CommonController", description = "common operation")
public class CommonController {

    @Autowired
    private CommonService commonService;

    @Autowired
    private UserService userService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private AuditService auditService;

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private DateUtill dateUtill;



    @Autowired
    AuthenticationManager authenticationManager;
    @RequestMapping(value = "/logout", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<?> logout(Authentication authentication) {

        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();

        Optional<User> user = userRepository.findByUserName(userPrincipal.getUsername());
        if (user.isPresent()) {
            auditService.saveAudit(user.get().getId(), user.get().getUserName() , user.get().getUserType() , user.get().getEmail(), "LOGOUT", "User LogOut", user.get().getUserType(),null, null);
            refreshTokenService.delete(user.get().getId());

        } else {
            return new ResponseEntity<Status> (new Status("403", "User Not Logged in !!!"), HttpStatus.FORBIDDEN);
        }

        return new ResponseEntity<Status> (new Status("200", "User logged out successfully!"), HttpStatus.OK);
    }


    @PostMapping("/updatePassword")
    public ResponseEntity updatePassword(@RequestBody PasswordRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Authentication authentication1 = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userDetails.getUsername(), request.getOldPassword()));
        if (authentication1.isAuthenticated()) {
            if (request.getOldPassword().equalsIgnoreCase(request.getNewPassword())) {
                return new ResponseEntity(new Status("403", "Old Password AND NEW Password Same!!!!"), HttpStatus.FORBIDDEN);
            }
            userService.updatePassword(request, userDetails.getUsername());

            return new ResponseEntity(new Status("Password updated successfully"), HttpStatus.OK);
        } else {
            return new ResponseEntity(new Status("403", "Old Password Not Match!!!!"), HttpStatus.FORBIDDEN);
        }

    }


    @GetMapping("/categorylist")
    public ResponseEntity<?> categoryList() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        List<Category> categoryList = commonService.categoryList();
        return new ResponseEntity<>(categoryList, HttpStatus.OK);
    }

    @PostMapping("/category")
    public ResponseEntity<?> createCategory(@RequestBody Category category) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        commonService.createCategory(category);
        return new ResponseEntity<>(new Status("200", "Category Created Successfully!!!!"), HttpStatus.OK);
    }

    @GetMapping("/checkdate")
    public ResponseEntity<?> createNotification() {
        dateUtill.getNGDate();
        return new ResponseEntity<>(new Status("200", "Category Created Successfully!!!!"), HttpStatus.OK);
    }


}
