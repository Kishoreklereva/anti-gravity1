package com.complisutra.risk.app.domain.entity;


import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Table(name = "risk")
public class Risk extends BaseEntity implements Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "risk_id")
    private int riskID;

    @Column(name="level1_basel_business_line")
    private String level1BaselBusinessLine;

    @Column(name="level2_basel_business_line")
    private String level2BaselBusinessLine;

    @Column(name="level1_event_category")
    private String level1EventCategory;

    @Column(name="level2_event_category")
    private String level2EventCategory;

    @Column(name = "risk_description")
    private String riskDescription;

    @Column(name = "risk_category")
    private String riskCategory;

    @Column(name = "risk_sub_category")
    private String riskSubCategory;

    @Column(name = "risk_owner")
    private String riskOwner;

    @Column(name = "frequency")
    private String frequency;

    @Column(name = "risk_number")
    private String riskNumber;

    @Column(name = "internal_activity_mapping")
    private String internalActivityMapping;

    @Column(name = "risk_probability")
    private String riskProbability;

    @Column(name = "risk_severity")
    private String riskSeverity;

//    @Column(name = "inherent_risk_rating")
//    private String inherentRiskRating;

//    @Column(name = "residual_risk_rating")
//    private String residualRiskRating;

//    @Column(name = "residual_risk_category")
//    private String residualRiskCategory;

//    @Column(name = "risk_weightage")
//    private String riskWeightage;

//    @Column(name = "financial_reporting_assertions")
//    private String financialReportingAssertions;

    @Column(name = "is_active")
    private boolean isActive;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
