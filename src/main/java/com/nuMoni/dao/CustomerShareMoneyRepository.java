package com.nuMoni.dao;

import com.nuMoni.model.CustomerShareMoney;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerShareMoneyRepository extends MongoRepository<CustomerShareMoney,String> {


}
