package com.complisutra.user.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "user_organisation_mapping")
public class UserOrganisationMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_organisation_mapping_id")
    private int userOrganisationMappingID;

    @Column(name = "user_id")
    private int userID;

    @Column(name = "organisation_id")
    private int organisationID;

    @Column(name = "is_active")
    private boolean isActive;
}
