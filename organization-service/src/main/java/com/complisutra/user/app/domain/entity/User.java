package com.complisutra.user.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * @author payal bopche
 */

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "user")
@Builder
public class User extends BaseEntity {

    @Id
    @Column(name = "user_id")
    private int userID;

    /*@OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private UserProfile userProfile;*/

    @Column(name = "password")
    private String password;


    @Column(name = "is_lock")
    private boolean lockFlag;

    @Column(name = "is_password_reset")
    private boolean isPasswordReset;

    @Column(name = "failed_count")
    private Integer failedCount;

    @Column(name = "success_attempt_time")
    private LocalDateTime successAttemptTime;

    @Column(name = "failed_attempt_time")
    private LocalDateTime failedAttemptTime;

    @Column(name = "success_count")
    private Integer successCount;

    @Column(name = "lock_time")
    private LocalDateTime lockTime;


}
