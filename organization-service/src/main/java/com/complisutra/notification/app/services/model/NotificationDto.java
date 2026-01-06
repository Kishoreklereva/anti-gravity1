package com.complisutra.notification.app.services.model;

import lombok.*;

import java.sql.Date;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor

public class NotificationDto {

	private int notificationID;
    private String noteTitle;
    private String noteContent;
    private Date noteDate;
    private int orgId;
    private String entity;
    private int entityOpt;
    
}
