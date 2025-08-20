package com.nuMoni.payload.request;


import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
public class ShareMoneyRequest {

    @NotNull(message = "sendCustomerId is mandatory")
    private String sendCustomerId; // customer Id

    @NotNull(message = "receiveCustomerId is mandatory")
    private String receiveCustomerId; // customer Id

    private Double transactionAmount;
}
