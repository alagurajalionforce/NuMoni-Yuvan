package com.nuMoni.dao;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.nuMoni.model.ERole;
import com.nuMoni.model.Role;

public interface RoleRepository extends MongoRepository<Role, String> {


  Optional<Role> findByName(ERole name);

  Optional<Role> findByName(String name);
}
