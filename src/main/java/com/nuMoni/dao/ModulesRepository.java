package com.nuMoni.dao;

import com.nuMoni.model.Modules;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ModulesRepository extends MongoRepository<Modules, String> {

    Optional<Modules> findByName(String name);
}
