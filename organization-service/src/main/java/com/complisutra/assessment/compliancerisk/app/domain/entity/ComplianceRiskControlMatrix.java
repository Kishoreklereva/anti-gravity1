package com.complisutra.assessment.compliancerisk.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
//@Audited
@Table(name= "compliance_risk_control_matrix")
public class ComplianceRiskControlMatrix extends BaseEntity {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "compliance_risk_control_matrix_id")
        private int complianceRiskControlMatrixID;

        @Column(name = "organisation_id")
        private int organisationID;

        @Column(name = "department_id")
        private int departmentID;

        @Column(name = "product_id")
        private int productID;

        @Column(name = "theme_id")
        private int themeID;

        @Column(name = "group_circular_id")
        private int groupCircularID;

        @Column(name = "circular_id")
        private int circularID;

        @Column(name = "attachment_path")
        private String attachmentPath;

        @Column(name = "timeline")
        private LocalDateTime timeline;

        @Column(name = "status")
        private String status;

        @Column(name = "assessment_initiation")
        private LocalDateTime assessmentInitiation;

        @Column(name = "assessment_performed_on")
        private LocalDateTime assessmentPerformedOn;

        @Column(name = "notes")
        private String notes;

        @Column(name = "cra_serial_no")
        private String craSerialNo;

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
