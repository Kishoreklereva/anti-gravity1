package com.complisutra.incident.app.domain.entity;

import com.complisutra.common.audit.ComplisutraAuditAware;
import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "incident")
@Audited
@EntityListeners(ComplisutraAuditAware.class)
public class Incident extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "incident_id")
    private Integer incidentID;

    @Column(name = "organisation_id")
    private Integer organisationID;

    @Column(name = "department_id")
    private Integer departmentID;

    @Column(name = "branch_id")
    private Integer branchID;

    // ================= CATEGORY =================

    @Column(name = "category")
    private String category;

    @Column(name = "sub_category")
    private String subCategory;

    // ================= PROCESS / RISK =================

    @Column(name = "risk_id")
    private Integer riskID;

    @Column(name = "process_id")
    private Integer processID;

    @Column(name = "sub_process_id")
    private Integer subProcessID;

    // ================= BASEL =================

    @Column(name = "level1_basel_business_line")
    private String level1BaselBusinessLine;

    @Column(name = "level2_basel_business_line")
    private String level2BaselBusinessLine;

    // ================= EVENT CATEGORY =================

    @Column(name = "level1_event_category")
    private String level1EventCategory;

    @Column(name = "level2_event_category")
    private String level2EventCategory;

    // ================= INCIDENT DETAILS =================

    @Column(name = "description_of_the_incident", columnDefinition = "TEXT")
    private String descriptionOfTheIncident;

    @Column(name = "date_of_detection_of_the_incident")
    private LocalDateTime dateOfDetectionOfTheIncident;

    @Column(name = "action_taken", columnDefinition = "TEXT")
    private String actionTaken;

    @Column(name = "long_term_action", columnDefinition = "TEXT")
    private String longTermAction;

    @Column(name = "date_of_reporting")
    private LocalDateTime dateOfReporting;

    @Column(name = "root_cause_of_the_event", columnDefinition = "TEXT")
    private String rootCauseOfEvent;

    // ================= LOSS DETAILS =================

    @Column(name = "actual_loss")
    private BigDecimal actualLoss;

    @Column(name = "near_miss_event")
    private BigDecimal nearMissEvent;

    @Column(name = "estimated_loss_amount")
    private BigDecimal estimatedLossAmount;

    @Column(name = "net_actual_loss")
    private BigDecimal netActualLoss;

    @Column(name = "net_actual_loss_with_insurance")
    private BigDecimal netActualLossWithInsurance;

    @Column(name = "insurance_other_recoveries", columnDefinition = "TEXT")
    private String insuranceOtherRecoveries;

    // ================= USER / APPROVAL =================

    @Column(name = "identifier")
    private String identifier;

    @Column(name = "approver")
    private String approver;

    @Column(name = "contributing_factor_reason", columnDefinition = "TEXT")
    private String contributingFactorReason;

    @Column(name = "creator_notes", columnDefinition = "TEXT")
    private String creatorNotes;

    @Column(name = "validator_notes", columnDefinition = "TEXT")
    private String validatorNotes;

    @Column(name = "approver_notes", columnDefinition = "TEXT")
    private String approverNotes;

    @Column(name = "rejector_notes", columnDefinition = "TEXT")
    private String rejectorNotes;

    // ================= WORKFLOW =================

    @Column(name = "status")
    private String status;

    @Column(name = "current_role")
    private String currentRole;

    @Column(name = "pending_with_role")
    private String pendingWithRole;   // ✅ THIS WAS MISSING (MAIN FIX)

    @Column(name = "workflow_stage")
    private String workflowStage;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "incident_serial_no")
    private String incidentSerialNo;

    // ================= LARGE TEXT / JSON =================

    @Column(name = "evidence_upload", columnDefinition = "TEXT")
    private String evidenceUpload;

    @Column(name = "remediation_suggestion", columnDefinition = "TEXT")
    private String remediationSuggestion;

    @Column(name = "investigation_checklist", columnDefinition = "TEXT")
    private String investigationChecklist;

    @Column(name = "gap_detections", columnDefinition = "TEXT")
    private String gapDetections;

    @Column(name = "investigation", columnDefinition = "TEXT")
    private String investigation;

    @Column(name = "similar_past_incidents", columnDefinition = "TEXT")
    private String similarPastIncidents;

    @Column(name = "impact_assessment", columnDefinition = "TEXT")
    private String impactAssessment;
}