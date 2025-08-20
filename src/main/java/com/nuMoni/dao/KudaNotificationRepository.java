package com.nuMoni.dao;

import com.nuMoni.model.KudaNotification;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KudaNotificationRepository extends MongoRepository<KudaNotification, String> {


}
