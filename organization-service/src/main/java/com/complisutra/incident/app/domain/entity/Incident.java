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
    @Column(name="incident_id")
    private Integer incidentID;

    @Column(name="organisation_id")
    private Integer organisationID;

    @Column(name="department_id")
    private Integer departmentID;

    @Column(name="branch_id")
    private Integer branchID;

    @Column(name="category")
    private String category;

    @Column(name="sub_category")
    private String subCategory;

    @Column(name="risk_id")
    private Integer riskID;

    @Column(name="process_id")
    private Integer processID;

    @Column(name="sub_process_id")
    private Integer subProcessID;

    @Column(name="level1_basel_business_line")
    private String level1_basel_business_line;

    @Column(name="level2_basel_business_line")
    private String level2_basel_business_line;

    @Column(name="level1_event_category")
    private String level1EventCategory;

    @Column(name="level2_event_category")
    private String level2EventCategory;

//    @Column(name="what_happened")
//    private  String whatHappened;

    @Column(name="description_of_the_incident")
    private  String descriptionOfTheIncident;

    @Column(name="date_of_detection_of_the_incident")
    private LocalDateTime dateOfDetectionOfTheIncident;

    @Column(name="action_taken")
    private  String actionTaken;

    @Column(name="long_term_action")
    private  String longTermAction;

//    @Column(name="reported_to_risk_team_on")
//    private LocalDateTime reportedToRiskTeamOn;

    @Column(name="date_of_reporting")
    private LocalDateTime dateOfReporting;

    @Column(name="root_cause_of_the_event")
    private String rootCauseOfEvent ;

//    @Column(name="total_gain_amount")
//    private BigDecimal totalGainAmount;

    @Column(name="actual_loss")
    private BigDecimal actualLoss;

    @Column(name="near_miss_event")
    private BigDecimal nearMissEvent;

    @Column(name="estimated_loss_amount")
    private BigDecimal estimatedLossAmount;

    @Column(name="net_actual_loss")
    private BigDecimal netActualLoss;

    @Column(name="net_actual_loss_with_insurance")
    private BigDecimal netActualLossWithInsurance;

    @Column(name="insurance_other_recoveries")
    private String insuranceOtherRecoveries;

    @Column(name="identifier")
    private String identifier;

    @Column(name="approver")
    private String approver;

    @Column(name="contributing_factor_reason")
    private String contributingFactorReason;

    @Column(name="creator_notes")
    private String creatorNotes;

    @Column(name="validator_notes")
    private String validatorNotes;

    @Column(name="approver_notes")
    private String approverNotes;

    @Column(name="status")
    private String status;

    @Column(name="is_active")
    private boolean isActive;

    @Column(name = "incident_serial_no")
    private String incidentSerialNo;

}
