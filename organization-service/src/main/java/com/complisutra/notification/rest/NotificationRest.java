package com.complisutra.notification.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.notification.app.services.Notifications;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;


@RestController
@SecurityRequirement(name = "complisutraapi")
@EnableMethodSecurity
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class NotificationRest implements INotificationRest {

	
    @Autowired
    Notifications notifications;

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<ComplisutraApiResponse> fetchNotification(Long orgId) throws ComplisutraException {
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Get notifications successfully!")
                        .data(notifications.fetchNotificationsByOrgId(orgId))
                        .build());
    }
    
    @Override
    public ResponseEntity<ComplisutraApiResponse> deleteNotification(
            @RequestParam(value = "notificationId", required = true) Long notificationId,
            @RequestParam(value = "orgId", required = true) Long orgId) throws ComplisutraException {
            String result = notifications.deleteNotificationById(notificationId,orgId);

            return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                    .body(ComplisutraApiResponse.builder()
                            .success(Boolean.TRUE)
                            .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                            .message("Notification deleted successfully!")
                            .data(result)
                            .build());
      
    }
    
}
