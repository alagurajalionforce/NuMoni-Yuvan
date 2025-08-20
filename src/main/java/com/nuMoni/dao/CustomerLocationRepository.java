package com.nuMoni.dao;

import com.nuMoni.model.CustomerLocation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerLocationRepository extends MongoRepository<CustomerLocation, String> {

    List<CustomerLocation> findByCustomerId(String customerId);
}
