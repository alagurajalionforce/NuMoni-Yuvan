package com.nuMoni.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "otp")
public class Otp {

  @Id
  private String id;

  @NotBlank
  @Size(max = 50)
  private String userName;

  @NotBlank
  @Size(max = 6)
  private Long otp;
  
  @NotBlank
  @Size(max = 120)
  private Long expiryTime;
  
 

}
