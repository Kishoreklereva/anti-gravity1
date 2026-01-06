package com.complisutra.user.app.services.model;

import com.complisutra.common.fileUpload.model.BaseDTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserProfileResponseDto extends BaseDTO {
    private int userID;
    private String userName;
    private String prefix;
    private String firstName;
    private String middleName;
    private String lastName;
    private String fullName;
    private String dob;
    private String country;
    private String state;
    private String city;
    private String address;
    private String email;
    private String mobileNo;
    private String whatsappMobileNo;
    private String organisationName;
    private String department;
    private int organisationID;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    public String getFullName() {
        return prefix+ " " + firstName + " " + middleName + " " + lastName;
    }
}
