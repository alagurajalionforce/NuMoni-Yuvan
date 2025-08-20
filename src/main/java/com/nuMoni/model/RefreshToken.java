package com.nuMoni.model;

import java.time.Instant;
import java.util.Date;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "refreshtoken")
public class RefreshToken {

    @Id
    private String id;

    @NotBlank
    @Size(max = 120)
    private String refreshToken;

    @NotBlank
    private Instant expiryDate;

    @NotBlank
    @Size(max = 120)
    private String userName;

    @NotBlank
    @Size(max = 120)
    private String userId;

    @CreatedDate
    private Date createdDt;

    @LastModifiedDate
    private Date updatedDt;

}
