package com.nuMoni.dao;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.nuMoni.model.BusinessImage;


public interface BusinessImageRepository extends MongoRepository<BusinessImage, String> {

  Optional<BusinessImage> findByUserId(String userId);

  Optional<BusinessImage> findById(ObjectId id);

}
