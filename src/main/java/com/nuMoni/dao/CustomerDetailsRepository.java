package com.nuMoni.dao;

import com.nuMoni.model.CustomerDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CustomerDetailsRepository extends MongoRepository<CustomerDetails, String> {




    Optional<CustomerDetails> findByUserId(String userId);

    Optional<CustomerDetails> findByKudaAccountNumber(String kudaAccountNumber);

    Page<CustomerDetails> findAll(Pageable pageable);

    @Query("{ name: { $regex: ?0 , $options: 'i' } } ")
    Page<CustomerDetails> findAll(String Name, Pageable pageable);
}
