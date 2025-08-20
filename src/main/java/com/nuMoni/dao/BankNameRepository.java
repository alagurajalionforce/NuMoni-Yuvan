package com.nuMoni.dao;

import com.nuMoni.model.BankName;
import com.nuMoni.model.BusinessImage;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BankNameRepository extends MongoRepository<BankName,String> {

    Optional<BankName> findByBanknameAndBankcode(String bankname,String bankcode);

}
