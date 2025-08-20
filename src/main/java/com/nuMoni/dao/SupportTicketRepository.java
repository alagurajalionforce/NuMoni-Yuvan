package com.nuMoni.dao;

import com.nuMoni.model.SupportTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupportTicketRepository extends MongoRepository<SupportTicket,String> {


    Page<SupportTicket> findAll(Pageable pageable);

}
