package com.nuMoni.dao;

import com.nuMoni.model.DealImage;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealImageRepository extends MongoRepository<DealImage,String> {

    List<DealImage> findByDealId(String dealId);
}
