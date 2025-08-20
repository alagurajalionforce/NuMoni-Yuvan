package com.nuMoni.services;

import com.nuMoni.dao.UserRepository;
import com.nuMoni.model.Status;
import com.nuMoni.model.User;
import com.nuMoni.payload.request.ReferRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Stack;

@Service
public class ReferService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    SmsService smsService;


    public ResponseEntity<?> refer(ReferRequest request, String userName) {
        Optional<User> userData = userRepository.findByUserName(userName);
        if (userData.isPresent()) {
            smsService.sendReferRequest(userData.get().getPhoneNumber(), request.getText(), userName, userData.get().getId());
            return new ResponseEntity<Status>( new Status("200","Refer Sent Successfully this phoneNo : " + request.getPhoneNo()), HttpStatus.OK);
        } else {
            return new ResponseEntity<Status>(HttpStatus.BAD_REQUEST);
        }

    }


}
