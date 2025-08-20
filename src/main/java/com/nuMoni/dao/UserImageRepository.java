package com.nuMoni.dao;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.nuMoni.model.UserImage;

public interface UserImageRepository extends MongoRepository<UserImage, String> {
  Optional<UserImage> findByUserId(String userId);
  Optional<UserImage> findById(ObjectId id);


}
