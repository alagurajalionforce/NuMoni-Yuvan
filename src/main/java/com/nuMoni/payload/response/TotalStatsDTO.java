package com.nuMoni.payload.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TotalStatsDTO {
    private long issuedCustomers;
    private String issuedRewardPoints;
    
    private long redeemedCustomers;
    private String redeemedRewardPoints;

}