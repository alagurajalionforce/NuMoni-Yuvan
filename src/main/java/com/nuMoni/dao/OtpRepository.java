package com.nuMoni.dao;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.nuMoni.model.Otp;

public interface OtpRepository extends MongoRepository<Otp, String> {
  Optional<Otp> findByUserName(String username);

 
}
