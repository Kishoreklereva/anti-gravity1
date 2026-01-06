package com.complisutra.user.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * @author payal bopche
 */

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "user_profile")
public class UserProfile extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userID;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "prefix")
    private String prefix;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "middle_name")
    private String middleName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "date_of_birth")
    private String dob;

    @Column(name = "country_name")
    private String country;

    @Column(name = "state")
    private String state;

    @Column(name = "city")
    private String city;

    @Column(name = "address")
    private String address;

    @Column(name = "email")
    private String email;

    @Column(name = "mobile_no")
    private String mobileNo;

    @Column(name = "whatsapp_mobile_no")
    private String whatsappMobileNo;

    @Column(name = "organisation_id")
    private Integer organisationID;

    @Column(name = "is_active")
    private boolean isActive;

    /*@OneToOne(mappedBy = "userProfile", cascade = CascadeType.ALL)
    @PrimaryKeyJoinColumn
    private User user ;*/


}
