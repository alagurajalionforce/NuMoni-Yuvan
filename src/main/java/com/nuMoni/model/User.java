package com.nuMoni.model;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "authuser")
public class User {

    @Id
    private String id;

    @NotBlank
    @Size(max = 20)
    private String userType;

    @NotBlank
    @Size(max = 20)
    private String email;

    @NotBlank
    @Size(max = 50)
    private String userName;

    @NotBlank
    @Size(max = 120)
    private String password;

    @NotBlank
    @Size(max = 20)
    private String phoneNumber;

    @NotBlank
    @Size(max = 50)
    private String name;


    private String firstName;

    private String lastName;

    private String status;

    @CreatedDate
    private Date createdDt;

    @LastModifiedDate
    private Date updatedDt;

    private boolean temporary;

    @DBRef
    private Set<Role> roles = new HashSet<>();

    public User(String username, String password) {
        this.userName = username;
        this.password = password;
    }

}
