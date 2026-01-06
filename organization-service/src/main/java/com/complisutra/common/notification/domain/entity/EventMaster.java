package com.complisutra.common.notification.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notification_event_master")
@Getter
@Setter
@NoArgsConstructor
public class EventMaster extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_master_id")
    private Integer eventMasterId;

    @Column(name = "event_name")
    private String eventName;

    @Column(name = "event_description")
    private String eventDescription;

    @Column(name = "is_email_required")
    private Boolean isEmailRequired;

    @Column(name = "email_subject")
    private String  emailSubject;

    @Column(name = "message_template")
    private String  messageTemplate;

    @Column(name = "email_template")
    private Boolean emailTemplate;

    @Column(name = "is_active")
    private Boolean isActive;

}
