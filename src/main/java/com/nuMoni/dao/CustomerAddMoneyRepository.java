package com.nuMoni.dao;

import com.nuMoni.model.CustomerAddMoney;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerAddMoneyRepository extends MongoRepository<CustomerAddMoney, String> {


}
