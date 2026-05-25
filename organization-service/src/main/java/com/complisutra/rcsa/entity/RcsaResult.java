package com.complisutra.rcsa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rcsa_result")
@Getter
@Setter
public class RcsaResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rcsa_result_id")
    private Long rcsaResultId;

    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "parent_reference_id")
    private Integer parentReferenceId;

    @Column(name = "parent_refrence_type")
    private String parentReferenceType;

    @Column(name = "reference_id")
    private Integer referenceId;

    @Column(name = "residual_risk")
    private BigDecimal residualRisk;

    @Column(name = "residual_risk_interpretation")
    private String residualRiskInterpretation;

    @Column(name = "risk_control_matrix_id")
    private Integer riskControlMatrixId;

    @Column(name = "type")
    private String type;

    @Column(name = "ai_process_submission_id")
    private Long aiProcessSubmissionId;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "department_id")
    private String departmentId;

    @Column(name = "interpretation")
    private String interpretation;

    @Column(name = "process_id")
    private String processId;

    @Column(name = "product_id")
    private String productId;

    @Column(name = "status")
    private String status;
}