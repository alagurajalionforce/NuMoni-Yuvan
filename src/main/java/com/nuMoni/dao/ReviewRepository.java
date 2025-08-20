package com.nuMoni.dao;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.nuMoni.model.Review;

public interface ReviewRepository extends MongoRepository<Review, String> {

    List<Review> findByMerchantId(String merchantId);

    Page<Review> findByMerchantId(String merchantId, Pageable pageable);
}

