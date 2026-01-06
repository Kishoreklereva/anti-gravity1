package com.complisutra.authentication.model;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class UserModel implements Serializable {
    private int userID;
    private String userName;
    private String prefix;
    private String firstName;
    private String middleName;
    private String lastName;
    private String email;
    private String mobileNo;
    private int organisationID;
    private String password;
    private boolean isLock;
    private int failedCount;
    private LocalDateTime successAttemptTime;
    private LocalDateTime failedAttemptTime;
    private int successCount;
    private LocalDateTime lockTime;
    private List<String> roles;
    private boolean isPasswordReset;
    private int parentOrganisationID;
}
