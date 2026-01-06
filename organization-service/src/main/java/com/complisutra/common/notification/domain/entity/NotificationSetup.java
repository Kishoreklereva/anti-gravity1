package com.complisutra.common.notification.domain.entity;


import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notification_setup")
@Getter
@Setter
@NoArgsConstructor
public class NotificationSetup extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Integer notificationID;

    @Column(name = "e_user_id")
    private String eUserID;

    @Column(name = "e_from_email")
    private String eFromEmail;

    @Column(name = "e_password")
    private String ePassword;
    
    @Column(name = "e_host")
    private String eHost;

    @Column(name = "e_port")
    private String ePort;

    @Column(name = "e_is_ssl")
    private boolean eIsSsl;


    @Column(name = "e_ssl_trust")
    private String eSslTrust;

    @Column(name = "e_key")
    private String eKey;

    @Column(name = "e_opt_user_id")
    private String eOtpUserID;

    @Column(name = "e_opt_password")
    private String eOtpPassword;

    @Column(name = "e_otp_from_email")
    private String eOtpFromEmail;

    @Column(name = "param1_label")
    private String  param1Label;

    @Column(name = "param1_value")
    private String param1Value;

    @Column(name = "e_adapter_class")
    private String eAdapterClass;


}
