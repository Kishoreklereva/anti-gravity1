package com.complisutra.common.notification.services.adapters;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.fileUpload.model.BaseDTO;
import com.complisutra.common.notification.domain.entity.NotificationSetup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;

public abstract class AbstractMessageAdapter implements MessageAdapter {

    @Autowired
    protected RestTemplate restTemplate;

    @Override
    public Object processMessage(BaseDTO abstractEntityDTO, NotificationSetup notificationSetup) throws ComplisutraException {
        return sendMessage(abstractEntityDTO,  notificationSetup);
    }

    protected abstract  Object sendMessage(BaseDTO abstractEntityDTO, NotificationSetup notificationSetup) throws ComplisutraException;



}
