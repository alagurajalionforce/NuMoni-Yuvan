package com.nuMoni.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CustomerPinSetUpRequest {

    @NotBlank
    @Size(min = 4, max = 4)
    private String pin;

    private String username;
    
}
