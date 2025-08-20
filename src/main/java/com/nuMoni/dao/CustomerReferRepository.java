package com.nuMoni.dao;

import com.nuMoni.model.CustomerRefer;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerReferRepository extends MongoRepository<CustomerRefer,String> {


}
