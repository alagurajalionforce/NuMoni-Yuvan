package com.nuMoni.dao;

import com.nuMoni.model.NuMoniTransactionFailure;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NuMoniTransactionFailureRepository extends MongoRepository<NuMoniTransactionFailure, String> {



}
