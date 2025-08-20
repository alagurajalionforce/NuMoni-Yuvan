package com.nuMoni.dao;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.nuMoni.model.ERole;
import com.nuMoni.model.User;

public interface UserRepository extends MongoRepository<User, String> {


  Optional<User> findByUserNameAndStatus(String username,String status);

  Optional<User> findByUserName(String username );



  Optional<User> findByUserNameAndUserType(String username, String userType );

  Optional<User> findByName(String username);

  Optional<User> findById(ObjectId id);
  
  @Query("{ 'roles.$id': ?0 }")
  List<User> findByRoleId(ObjectId roleId);


  Optional<User> findByPhoneNumber(String phoneNumber);

  Optional<User> findByPhoneNumberAndUserType(String phoneNumber, String userType);

  Optional<User> findByPhoneNumberAndTemporary(String phoneNumber,boolean temporary);

  Boolean existsByUserName(String username);

  Boolean existsByUserNameAndUserType(String username,  String userType );

  Boolean existsByPhoneNumber(String phoneNumber);

  Boolean existsByPhoneNumberAndUserType(String phoneNumber, String userType );

}
