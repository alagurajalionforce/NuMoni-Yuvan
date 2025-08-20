package com.nuMoni.dao;

import com.nuMoni.model.NuMoniTransactionSuccess;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NuMoniTransactionSuccessRepository extends MongoRepository<NuMoniTransactionSuccess, String> {


}
