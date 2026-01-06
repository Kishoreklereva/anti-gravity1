package com.complisutra.common.notification.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "email_template_master")
@Getter
@Setter
@NoArgsConstructor
public class EmailTemplateMaster extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "email_template_id")
    private Integer emailTemplateId;

    @JoinColumn(name = "event_master_id")
    @Column(name = "event_master_id")
    private Integer eventMasterId;

    @Column(name = "email_subject")
    private String emailSubject;

    @Column(name = "email_template")
    private String emailTemplate;

}
