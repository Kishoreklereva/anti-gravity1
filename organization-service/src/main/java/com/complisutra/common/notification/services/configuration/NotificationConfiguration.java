package com.complisutra.common.notification.services.configuration;

import com.complisutra.common.notification.domain.entity.NotificationSetup;
import com.complisutra.common.notification.domain.repository.NotificationSetupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.List;
import java.util.Properties;

@Configuration
public class NotificationConfiguration {
    @Autowired
    private NotificationSetupRepository notificationSetupRepository;

    @Bean
    public JavaMailSender javaMailSender() {

        List<NotificationSetup> notificationSetups = notificationSetupRepository.findAll();
        NotificationSetup notificationSetup = notificationSetups.isEmpty() ? null : notificationSetups.get(0);

        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(notificationSetup.getEHost());
        mailSender.setPort(Integer.parseInt(notificationSetup.getEPort())); // Set your SMTP port
        mailSender.setUsername(notificationSetup.getEUserID());
        mailSender.setPassword(notificationSetup.getEPassword());

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true"); // Enable TLS

        return mailSender;
    }
}
