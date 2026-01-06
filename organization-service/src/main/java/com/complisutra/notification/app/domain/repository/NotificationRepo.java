package com.complisutra.notification.app.domain.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.complisutra.notification.entity.Notification;


public interface NotificationRepo extends JpaRepository<Notification, Long> {
    List<Notification> findByOrgId(Long orgId);
    
    @Modifying
    @Query(value = "DELETE FROM inapp_notification " +
            "WHERE note_id =:notificationId", 
    nativeQuery = true)
    @Transactional
    void deleteByIdAndOrgId(Long notificationId);
    
    
    @Query(value = "SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END " +
            "FROM inapp_notification " +
            "WHERE note_id = :noteId AND org_id = :orgId", 
    nativeQuery = true)
   int existsByNoteIdAndOrgId(Long noteId, Long orgId);



}
