package com.complisutra.common.notification.services;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.notification.domain.entity.NotificationSetup;
import com.complisutra.common.notification.services.adapters.MessageAdapter;
import com.complisutra.common.notification.services.dto.NotificationMessage;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class NotificationFactory {


    @Autowired
    private ApplicationContext applicationContext;

    public List<MessageAdapter> messageAdapterList(NotificationMessage notificationMessage, NotificationSetup notificationSetup) throws ComplisutraException {
        List<MessageAdapter> adapters = new ArrayList<>();
        try {

            if (StringUtils.equals(notificationMessage.getIsEmail(), "Y")) {
                String clazz = notificationSetup.getEAdapterClass();
                adapters.add(StringUtils.isNotBlank(clazz) ? (MessageAdapter)applicationContext.getBean(Class.forName(clazz)) : (MessageAdapter)applicationContext.getBean("emailAdapter"));
            }
        }catch (Exception ex){
            throw new ComplisutraException(ex.getMessage());
        }

        return adapters;
    }
}
