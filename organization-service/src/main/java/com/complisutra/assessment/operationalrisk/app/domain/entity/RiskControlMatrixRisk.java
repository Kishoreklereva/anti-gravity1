package com.complisutra.assessment.operationalrisk.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Table(name= "risk_control_matrix_risk")
public class RiskControlMatrixRisk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "risk_control_matrix_risk_id")
    private Integer riskControlMatrixRiskID;

    @Column(name = "risk_id")
    private Integer riskID;

    @Column(name = "process_id")
    private Integer processID;

    @Column(name = "risk_probability")
    private String riskProbability;

    @Column(name = "risk_severity")
    private String riskSeverity;

    @Column(name = "frequency")
    private String frequency;

    @Column(name = "risk_control_matrix_id")
    private Integer riskControlMatrixID;

    @Column(name = "residual_risk")
    private BigDecimal residualRisk;

    @Column(name = "residual_risk_interpretation")
    private String residualRiskInterpretation;

    @Column(name = "notes")
    private String notes;

    @Transient
    private  Integer organisationID;
}
