package com.complisutra.assessment.compliancerisk.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
//@Audited
@Table(name= "compliance_risk_control_matrix_risk")
public class ComplianceRiskControlMatrixRisk {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "compliance_risk_control_matrix_risk_id")
    private Integer complianceRiskControlMatrixRiskID;

    @Column(name = "risk_id")
    private Integer riskID;

    @Column(name = "circular_id")
    private Integer circularID;

    @Column(name = "on_business_continuity")
    private Integer onBusinessContinuity;

    @Column(name = "penalties")
    private Integer penalties;

    @Column(name = "legal_action")
    private Integer legalAction;

    @Column(name = "reputation")
    private Integer reputation;

    @Column(name = "change_in_regulation")
    private Integer changeInRegulation;

    @Column(name = "change_in_business")
    private Integer changeInBusiness;

    @Column(name = "change_in_process")
    private Integer changeInProcess;

    @Column(name = "external_panel_action_by_regulation")
    private Integer externalPanelActionByRegulation;

    @Column(name = "level_of_training_and_awareness")
    private Integer levelOfTrainingAndAwareness;

    @Column(name = "frequency")
    private String frequency;

    @Column(name = "residual_risk")
    private BigDecimal residualRisk;

    @Column(name = "residual_risk_interpretation")
    private String residualRiskInterpretation;

    @Column(name = "notes")
    private String notes;

    @Column(name = "compliance_risk_control_matrix_id")
    private int complianceRiskControlMatrixID;

    @Transient
    private  Integer organisationID;

    @Transient
    private  Integer departmentID;
}
