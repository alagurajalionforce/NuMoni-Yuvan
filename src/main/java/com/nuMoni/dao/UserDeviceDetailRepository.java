package com.nuMoni.dao;

import com.nuMoni.model.UserDeviceDetail;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface UserDeviceDetailRepository extends MongoRepository<UserDeviceDetail, String> {

    UserDeviceDetail findByUserIdAndDeviceId(String userId, String deviceId);

    List<UserDeviceDetail> findByUserId(String userId);
}
