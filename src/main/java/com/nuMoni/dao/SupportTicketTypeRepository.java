package com.nuMoni.dao;

import com.nuMoni.model.SupportTicketType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupportTicketTypeRepository extends MongoRepository<SupportTicketType,String> {


}
