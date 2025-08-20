package com.nuMoni.services;

import java.util.List;
import java.util.Optional;


import com.nuMoni.config.firebase.FCMService;
import com.nuMoni.model.UserDeviceDetail;
import com.nuMoni.payload.request.PushNotificationRequest;
import com.nuMoni.dao.UserDeviceDetailRepository;
import com.nuMoni.utils.DateUtill;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.nuMoni.model.Notification;
import com.nuMoni.model.User;
import com.nuMoni.dao.NotificationRepository;
import com.nuMoni.dao.UserRepository;

@Service
public class NotificationService {

	@Autowired
    NotificationRepository notificationRepository;
    
    @Autowired
	UserRepository userRepository;

    @Autowired
    FCMService fcmService;

    @Autowired
    DateUtill dateUtill;

    @Autowired
    UserDeviceDetailRepository userDeviceDetailRepository;

    public List<Notification> getUserNotifications(String userId, boolean read) {
    	Optional<User> user = userRepository.findByUserName(userId);
        Pageable pageable = PageRequest.of(0,100, Sort.by(Sort.Direction.DESC, "createdDt"));
    	return notificationRepository.findByUserIdAndRead(user.get().getId(), read, pageable);
    }

    public Notification createNotification(Notification notification, String userId) {
    	
    	Optional<User> user = userRepository.findByUserName(userId);
    	
    	notification.setUserId(user.get().getId());
        notification.setRead(false); // Assuming new notifications are unread
        notification.setCreatedDt(dateUtill.getNGDate());
        notification= notificationRepository.save(notification);
        sendPushNotification(user.get().getId(),notification.getTitle(), notification.getDescription());
        return notification;
    }

    
    
    public Notification createNotificationForAllUsers(Notification notification) {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            Notification userNotification = new Notification();
            userNotification.setTitle(notification.getTitle());
            userNotification.setDescription(notification.getDescription());
            userNotification.setUserId(user.getId());
            userNotification.setRead(false);
            userNotification.setCreatedDt(dateUtill.getNGDate());
            notificationRepository.save(userNotification);
            sendPushNotification(user.getId(),notification.getTitle(), notification.getDescription());
        }
        return notification;
    }

    
    public void markNotificationAsRead(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setUpdatedDt(dateUtill.getNGDate());
            notificationRepository.save(notification);
        }
    }
    
    
    public void markNotification(String username) {
    	
    	Optional<User> user = userRepository.findByUserName(username);

    	List<Notification> notifications =  notificationRepository.findByUserIdAndRead(user.get().getId(), false);
        if (notifications != null && notifications.size() >0) {
            for(Notification notification : notifications )
            {
            	notification.setRead(true);
                notification.setUpdatedDt(dateUtill.getNGDate());
                notificationRepository.save(notification);

            }
        }
    }

    public void sendPushNotification(String userId,String title,String message)  {
        List<UserDeviceDetail> details=userDeviceDetailRepository.findByUserId(userId);
        for(UserDeviceDetail userDeviceDetail:details){
            PushNotificationRequest request=new PushNotificationRequest();
            request.setMessage(message);
            request.setToken(userDeviceDetail.getDeviceId());
//            request.setToken("ddSx5mEgTmKyBN4DEWrphT:APA91bFQemSsIRBhBncaMhwbhbLo_hyWGdQFAXMC1_cVuupFAxDWvHCIbktWgXTX2yyf2XvZgnJTfXN_1tVp7Uox1_gNkyCFe0OGasWRRWuInHHfK3RM5Hfp4V8N5e_M42JjzYP1fgBY");
            request.setTitle(title);
            try {
                fcmService.sendMessageToToken(request);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }



    public void saveNotification( String userId ,String title, String message) {

        Notification notification = new Notification();
        notification.setDescription(message);
        notification.setTitle(title);
        notification.setUserId(userId);
        notification.setRead(false); // Assuming new notifications are unread
        notification.setCreatedDt(dateUtill.getNGDate()); // Assuming new notifications are unread
        notification= notificationRepository.save(notification);
        sendPushNotification(userId,notification.getTitle(), notification.getDescription());

    }
}

