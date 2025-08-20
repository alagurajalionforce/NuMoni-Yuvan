package com.nuMoni.dao;

import com.nuMoni.model.MerchantLocation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;


public interface MerchantLocationRepository extends MongoRepository<MerchantLocation, String> {

    List<MerchantLocation> findByMerchantId(String merchantId);
}
