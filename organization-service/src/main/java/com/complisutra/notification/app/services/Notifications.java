package com.complisutra.notification.app.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.complisutra.notification.app.domain.repository.NotificationRepo;
import com.complisutra.notification.entity.Notification;

@Service
public class Notifications implements INotifications {

    @Autowired
    private NotificationRepo notificationRepo;

    @Override
    public List<Notification> fetchNotificationsByOrgId(Long orgId) {
        try {
            return notificationRepo.findByOrgId(orgId);
        } catch (Exception e) {
            throw new RuntimeException("Error while fetching notifications for Org ID: " + orgId, e);
        }
    }
    
    
    public String deleteNotificationById(Long notificationId,Long orgId) {
    	if (notificationRepo.existsByNoteIdAndOrgId(notificationId, orgId) == 0) {
    	    throw new RuntimeException("Notification with ID " + notificationId + " and Org ID " + orgId + " does not exist.");
    	}
    	System.out.println("notificationId, orgId" + notificationId +"ff"+ orgId);

        notificationRepo.deleteByIdAndOrgId(notificationId);
        return "Notification with ID " + notificationId + " has been successfully deleted.";
    }

    
}
