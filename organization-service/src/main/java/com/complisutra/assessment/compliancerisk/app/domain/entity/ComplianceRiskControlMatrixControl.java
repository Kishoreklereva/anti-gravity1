package com.complisutra.assessment.compliancerisk.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
//@Audited
@Table(name= "compliance_risk_control_matrix_control")
public class ComplianceRiskControlMatrixControl {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "compliance_risk_control_matrix_control_id")
    private Integer complianceRiskControlMatrixControlID;

    @Column(name = "control_id")
    private Integer controlID;

    @Column(name = "level_of_review")
    private String levelOfReview;

    @Column(name = "level_of_automation")
    private String levelOfAutomation;

    @Column(name = "level_of_detection")
    private String levelOfDetection;

    @Column(name = "control_frequency")
    private String controlFrequency;

    @Column(name = "performance_of_control")
    private Integer performanceOfControl;

    @Column(name = "compliance_risk_control_matrix_risk_id")
    private Integer complianceRiskControlMatrixRiskID;

}
