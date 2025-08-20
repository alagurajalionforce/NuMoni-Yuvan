package com.nuMoni.payload.request;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CreateFavouriteRequest {

   public String id;
   public String dealId;
   public String customerId;
   public String category;
}
