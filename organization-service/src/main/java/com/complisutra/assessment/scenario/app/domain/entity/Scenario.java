package com.complisutra.assessment.scenario.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import org.springframework.instrument.classloading.InstrumentationLoadTimeWeaver;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Table(name= "scenario")
public class Scenario extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "scenario_id")
    private int scenarioID;

    @Column(name = "scenario_description")
    private String scenarioDescription;

    @Column(name = "organisation_id")
    private int organisationID;

    @Column(name = "causes_level_1")
    private String causesLevel1;

    @Column(name = "causes_level_2")
    private String causesLevel2;

    @Column(name = "effect")
    private String effect;

    @Column(name = "control")
    private String control;

    @Column(name = "mitigity_action")
    private String mitigityAction;

    @Column(name = "risk_event_type_level_1")
    private String riskEventTypeLevel1;

    @Column(name = "risk_event_type_level_2")
    private String riskEventTypeLevel2;

    @Column(name = "risk_event_type_level_3")
    private String riskEventTypeLevel3;

    @Column(name = "business_line_level_1")
    private String businessLineLevel1;

    @Column(name = "business_line_level_2")
    private String businessLineLevel2;

    @Column(name = "scenario_serial_no")
    private String scenarioSerialNo;

    @Column(name = "corporate_finance")
    private BigDecimal corporateFinance;

    @Column(name = "trading_and_sales")
    private BigDecimal tradingAndSales;

    @Column(name = "retail_banking")
    private BigDecimal retailBanking;

    @Column(name = "commercial_banking")
    private BigDecimal commercialBanking;

    @Column(name = "payment_and_settlement")
    private BigDecimal paymentAndSettlement;

    @Column(name = "agency_services")
    private BigDecimal agencyServices;

    @Column(name = "asset_management")
    private BigDecimal assetManagement;

    @Column(name = "retail_brokerage")
    private BigDecimal retailBrokerage;

    //
    @Column(name = "chance_of_occurance")
    private Integer chanceOfOccurance;

    @Column(name = "time_duration")
    private Integer timeDuration;

    @Column(name = "qualitatively")
    private Integer qualitatively;

    @Column(name = "financial_business_loss")
    private Integer financialBusinessLoss;

    @Column(name = "operational_distruption")
    private Integer operationalDistruption;

    @Column(name = "regulatory_penalty")
    private Integer regulatoryPenalty;

    @Column(name = "reputational_brand_impact")
    private Integer reputationalBrandImpact;

    @Column(name = "diversification_over_all_risk")
    private BigDecimal diversificationOverAllRisk;

    @Column(name = "status")
    private String status;

    @Column(name = "non_statistical_analysis_predicted_loss")
    private BigDecimal nonStatisticalAnalysisPredictedLoss;

    @Column(name = "creator_notes")
    private String  creatorNotes;

    @Column(name = "assesser_notes")
    private String assesserNotes;

    @Column(name = "approver_notes")
    private String approverNotes;

    @Column(name = "rejector_notes")
    private String rejectorNotes;

    @Column(name = "is_active")
    private boolean isActive;
}

