package com.nuMoni.dao;

import com.nuMoni.model.PaymentDetails;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentDetailsRepository extends MongoRepository<PaymentDetails, String> {


}
