package com.complisutra.organisation.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name= "organisation")
public class Organisation extends BaseEntity {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name = "organisation_id")
    private int organisationID;

    @Column(name = "organisation_name")
    private String organisationName;

    @Column(name = "organisation_type")
    private String organisationType;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "organisation_description")
    private String organizationDescription;

    @Column(name = "business_activity_and_volume")
    private String  businessActivityAndVolume;

    @Column(name = "number_of_non_compliance_reported")
    private String nonComplianceReported;

    @Column(name = "awareness_of_employees ")
    private String employeeAwareness ;

    @Column(name = "inc_dec_risk_changes_in_product_or_process")
    private String riskInProductOrProcess;

    @Column(name = "automation_of_the_requirements")
    private String  automationRequirement;


    @Column(name = "parent_id")
    private int parentID;

    @Column(name = "parent_organisation_id")
    private int parentOrganisationID;

    @Column(name = "revenue")
    private Integer revenue;

    @Column(name = "expenditure")
    private Integer expenditure;

    @Column(name = "market_share")
    private Integer marketShare;

    @Column(name = "technology")
    private Integer technology;

    @Column(name = "people_and_process")
    private Integer peopleAndProcess;

    @Column(name = "legal_and_regulatory")
    private Integer legalAndRegulatory;

    @Column(name = "external_complications")
    private Integer externalComplications;

    @Column(name = "market_and_reputation")
    private Integer marketAndReputation;

    @Column(name = "estimate_of_chance_on_enterprise_impact")
    private Integer estimateOfChanceOnEnterpriseImpact;

    @Column(name = "total_enterprise_risk")
    private Integer totalEnterpriseRisk;

    @Column(name = "total_enterprise_impact")
    private Integer totalEnterpriseImpact;

    @Column(name = "interpretation")
    private String interpretation;
}
