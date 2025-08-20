package com.nuMoni.dao;

import com.nuMoni.model.BankInformation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BankInformationRepository extends MongoRepository<BankInformation,String> {

    List<BankInformation> findByMerchantId(String merchantId);
}
