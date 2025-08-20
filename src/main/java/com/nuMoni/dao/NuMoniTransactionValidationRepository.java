package com.nuMoni.dao;

import com.nuMoni.model.NuMoniTransactionValidation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NuMoniTransactionValidationRepository extends MongoRepository<NuMoniTransactionValidation,String> {


}
