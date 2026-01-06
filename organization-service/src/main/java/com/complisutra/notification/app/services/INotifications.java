package com.complisutra.notification.app.services;

import java.util.List;

import com.complisutra.notification.entity.Notification;

public interface INotifications {
    List<Notification> fetchNotificationsByOrgId(Long orgId);

	String deleteNotificationById(Long notificationId, Long orgId);
}
