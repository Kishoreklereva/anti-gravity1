package com.complisutra.breachreporting.app.domain.entity;

import com.complisutra.common.audit.ComplisutraAuditAware;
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
@Table(name = "breach")
@Audited
@EntityListeners(ComplisutraAuditAware.class)
public class Breach extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="breach_id")
    private Integer breachID;

    @Column(name="breach_owner")
    private String breachOwner;

    @Column(name="internal_business_line")
    private String internalBusinessLine;

    @Column(name="date_of_breach")
    private LocalDateTime dateOfBreach;

    @Column(name="time_of_breach")
    private LocalDateTime timeOfBreach;

    @Column(name="reported_date")
    private LocalDateTime reportedDate;

    @Column(name="source_of_breach")
    private String sourceOfBreach;

    @Column(name="level1_risk_category")
    private String level1RiskCategory;

    @Column(name="level2_risk_category")
    private String level2RiskCategory;

    @Column(name="brief_description")
    private String briefDescription;

    @Column(name="detailed_description")
    private String detailedDescription;

    @Column(name="regulation_policy")
    private String regulationPolicy;

    @Column(name="category")
    private String category;

    @Column(name="severity")
    private String severity;

    @Column(name="actual_loss")
    private String actualLoss;

    @Column(name="estimated_loss")
    private String estimatedLoss;

    @Column(name="non_functional_impact")
    private String nonFinancialImpact;

    @Column(name="root_cause")
    private String rootCause;

    @Column(name="contributing_factor")
    private String contributingFactor;

    @Column(name="creator_comment")
    private String creatorComment;

    @Column(name="acceptor_comment")
    private String acceptorComment;

    @Column(name="remediater_comment")
    private String remediatorComment;

    @Column(name="approver_comment")
    private String approverComment;

    @Column(name="rejector_comment")
    private String rejectorComment;

    @Column(name="breach_attachment_path")
    private String breachAttachmentPath;

    @Column(name="status")
    private String status;

    @Column(name="breach_serial_number")
    private String breachSerialNumber;

    @Column(name = "organisation_id")
    private int organisationID;

    @Column(name = "organisation_type")
    private String organisationType;

    @Column(name = "risk_id")
    private int riskID;

    @Column(name = "risk_mapping_id")
    private int riskMappingID;

    @Column(name="is_active")
    private boolean isActive;

}
