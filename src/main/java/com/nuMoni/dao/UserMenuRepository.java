package com.nuMoni.dao;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.nuMoni.model.UserMenu;

public interface UserMenuRepository extends MongoRepository<UserMenu, String> {
  Optional<UserMenu> findByUserId(String userId);


}
