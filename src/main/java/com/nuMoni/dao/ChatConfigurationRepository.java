package com.nuMoni.dao;

import com.nuMoni.model.ChatConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatConfigurationRepository extends MongoRepository<ChatConfiguration,String> {

}
