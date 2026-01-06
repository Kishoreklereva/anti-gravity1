package com.complisutra.common.notification.services.adapters;

import com.complisutra.common.fileUpload.model.BaseDTO;
import com.complisutra.common.notification.domain.entity.NotificationSetup;
import com.complisutra.common.exception.ComplisutraException;
import org.springframework.stereotype.Component;

@Component
public interface MessageAdapter {
    Object processMessage(BaseDTO abstractEntityDTO, NotificationSetup notificationSetup) throws ComplisutraException;
}
