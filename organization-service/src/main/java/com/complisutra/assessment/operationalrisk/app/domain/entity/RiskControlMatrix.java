package com.complisutra.assessment.operationalrisk.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Table(name= "risk_control_matrix")
public class RiskControlMatrix extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "risk_control_matrix_id")
    private int riskControlMatrixID;

    @Column(name = "organisation_id")
    private int organisationID;

    @Column(name = "product_id")
    private int productID;

    @Column(name = "process_id")
    private int processID;

    @Column(name = "attachment_path")
    private String attachmentPath;

    @Column(name = "timeline")
    private LocalDateTime timeline;

    @Column(name = "department_id")
    private int departmentID;

    @Column(name = "status")
    private String status;

    @Column(name = "assessment_initiation")
    private LocalDateTime assessmentInitiation;

    @Column(name = "assessment_performed_on")
    private LocalDateTime assessmentPerformedOn;

    @Column(name = "notes")
    private String notes;

    @Column(name = "rcsa_serial_no")
    private String rcsaSerialNo;

    @Column(name = "organisation_residual_risk")
    private String organisationResidualRisk;

    @Column(name = "organisation_residual_risk_interpretation")
    private String organisationResidualRiskInterpretation;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "assessment_start_year")
    private LocalDateTime assessmentStartYear;

    @Column(name = "assessment_end_year")
    private LocalDateTime assessmentEndYear;

    @Column(name = "rejection_notes")
    private String rejectionNotes;

    @Column(name = "approver_notes")
    private String approverNotes;
}
