package com.nuMoni.dao;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.nuMoni.model.MerchantDetails;
import com.nuMoni.model.User;

public interface MerchantDetailsRepository extends MongoRepository<MerchantDetails, String> {

  Optional<MerchantDetails> findByUserId(String userId);

  Optional<MerchantDetails> findByRewardNumber(String rewardNumber);

 /* Optional<MerchantDetails> findByLipaNumber(String lipaNumber);*/

  List<MerchantDetails> findByUserIdNotIn(List<String> ids);


  
  @Query("{'nextDueDate': {$lt: ?0}}")
  List<MerchantDetails> findMerchantsWithDueDateBefore(Date currentDate);



  Page<MerchantDetails> findAll(Pageable pageable);
  @Query("{ businessName: { $regex: ?0, $options: 'i' } } ")
  Page<MerchantDetails> findAll(String Name, Pageable pageable);


 
}
