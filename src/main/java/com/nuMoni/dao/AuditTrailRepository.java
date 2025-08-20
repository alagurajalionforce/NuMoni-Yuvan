package com.nuMoni.dao;

import com.nuMoni.model.AuditTrail;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditTrailRepository extends MongoRepository<AuditTrail,String> {


}
