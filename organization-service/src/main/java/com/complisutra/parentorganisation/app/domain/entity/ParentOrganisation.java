package com.complisutra.parentorganisation.app.domain.entity;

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
@Table(name = "parent_organisation")
public class ParentOrganisation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "parent_organisation_id")
    private int parentOrganisationID;

    @Column(name = "organisation_name")
    private String organisationName;

    @Column(name = "gst_number")
    private String gstNumber;

    @Column(name = "pan_number")
    private String panNumber;

    @Column(name = "organisation_address")
    private String  organisationAddress;

    @Column(name = "organisation_logo")
    private String organisationLogo;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "type_of_organisation")
    private String typeOfOrganisation;

    @Column(name = "cin_number")
    private String cinNumber;

    @Column(name = "supervisory_authority")
    private String supervisoryAuthority;

    @Column(name = "type_of_authorisation")
    private String typeOfAuthorisation;

    @Column(name = "any_specific_regulatory_condition")
    private String anySpecificRegulatoryCondition;

}
