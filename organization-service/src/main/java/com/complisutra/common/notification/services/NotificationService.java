package com.complisutra.common.notification.services;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.notification.domain.entity.NotificationSetup;
import com.complisutra.common.notification.domain.repository.NotificationSetupRepository;
import com.complisutra.common.notification.services.dto.NotificationMessage;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

@Service
@EnableAsync
public class NotificationService {

    @Autowired
    private NotificationSetupRepository notificationSetupRepository;

    @Autowired
    private NotificationFactory notificationFactory;

    private final static Logger log = LoggerFactory.getLogger(NotificationService.class);


    @Async
    public void processMessage(NotificationMessage notificationMessage) throws ComplisutraException {
        List<NotificationSetup> notificationSetups = notificationSetupRepository.findAll();
        NotificationSetup notificationSetup = notificationSetups.isEmpty() ? null : notificationSetups.get(0);
        if(log.isDebugEnabled() || log.isTraceEnabled())
            log.debug(notificationMessage.toString());

        notificationFactory.messageAdapterList(notificationMessage, notificationSetup)
                .forEach(messageAdapter -> {
                    try {
                        messageAdapter.processMessage(notificationMessage, notificationSetup);
                        if(log.isDebugEnabled() || log.isTraceEnabled())
                            log.debug("TEST ..messageAdapter : " + messageAdapter.toString());
                    }catch (Exception ex){
                        ex.printStackTrace();
                    }
                } );


    }
}
