package com.nuMoni.payload.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatsDTO {
    private long totalCustomers;
    private String totalRewardPoints;
    private String status;
   
}