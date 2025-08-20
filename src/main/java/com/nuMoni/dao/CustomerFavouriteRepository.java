package com.nuMoni.dao;

import com.nuMoni.model.CustomerFavourite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerFavouriteRepository extends MongoRepository<CustomerFavourite, String> {


    Page<CustomerFavourite> getCustomerFavouriteByCustomerIdAndCategory(String customerId, String category, Pageable pageable);

    Page<CustomerFavourite> getCustomerFavouriteByCustomerId(String customerId,Pageable pageable);


    Optional<CustomerFavourite> findByDealId(String dealId);

}
