package com.nuMoni.dao;


import com.nuMoni.model.Deals;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
@Repository
public interface DealRepository extends MongoRepository<Deals,String> {


    List<Deals> findByUserIdAndNameRegex(String userId, String dealName);

    @Query("{ 'userId': ?0, 'name': { $regex: ?1, $options: 'i' } }")
    Page<Deals> findByUserIdAndNameLike(String userId, String name, Pageable pageable);

    List<Deals> findByUserId(String userId);

    Page<Deals> findByUserId(String userId, Pageable pageable);


    //List<Deals> findByStartDateGreaterThanEqualAndEndDateLessThanEqual(Date startDate, Date endDate);

    Page<Deals> findByStartDateGreaterThanEqualAndEndDateLessThanEqual(Date startDate, Date endDate, Pageable pageable);

    Page<Deals> findByStartDateGreaterThanEqual( Date startDate, Pageable pageable);
    Page<Deals> findByEndDateLessThanEqual( Date endDate, Pageable pageable);


    Page<Deals> findByUserIdAndStartDateGreaterThanEqualAndEndDateLessThanEqual(String merchantId, Date startDate, Date endDate, Pageable pageable);

    Page<Deals> findByUserIdAndStartDateGreaterThanEqual(String merchantId, Date startDate, Pageable pageable);

    Page<Deals> findByUserIdAndEndDateLessThanEqual(String merchantId, Date endDate, Pageable pageable);


}
