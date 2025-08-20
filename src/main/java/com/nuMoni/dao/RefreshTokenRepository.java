package com.nuMoni.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.nuMoni.model.RefreshToken;

public interface RefreshTokenRepository extends MongoRepository<RefreshToken, String> {
	
	
    Optional<RefreshToken> findByRefreshToken(String refreshToken);

    Optional<RefreshToken> findByUserName(String username);

    List<RefreshToken> findByUserId(String userId);

    Long deleteByUserName(String username);


}
