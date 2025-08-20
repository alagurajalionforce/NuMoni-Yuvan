package com.nuMoni.payload.response;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDTO {

    private String id;

    private String userName;

    private String email;

    private String phoneNumber;

    private String name;

    private String firstName;

    private String lastName;

    private String gender;

    private String businessName;

    private String tin;

    private List<String> category;

    private String location;


    private String merchantDetailsId;


    private Instant startDate;

    private Instant endDate;


    private String image;

    private String imageUrl;

    private String businessimage;

    private String businessimageUrl;


    private String website;

    private String whatsapp;

    private String facebook;

    private String instagram;

    private String twitter;

    private String linkedin;

    private String snapchat;

    private String tiktok;

    private String deviceId;

    private String idCardNo;

    private String nationalIdCardNo;

    private String businessReqNo;

    private String cacDocumentPath;

    private String reqCertificatePath;

    private String tinNo;

    private String tinPath;

    private String menuPath;


    // notification yes / no

    private boolean notification;

}
