package com.nuMoni.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
 
@Getter
@Setter
@NoArgsConstructor
public class ChangeEmailRequest {

    @NotBlank
    @Size(min = 3, max = 50)
    private String email;
 
   
    
}
