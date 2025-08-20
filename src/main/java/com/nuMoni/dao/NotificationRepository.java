package com.nuMoni.dao;

import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.nuMoni.model.Notification;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {

    List<Notification> findByUserIdAndRead(String userId, boolean read);

    List<Notification> findByUserIdAndRead(String userId, boolean read, Pageable pageable);

    List<Notification> findByUserId(String userId);
}

