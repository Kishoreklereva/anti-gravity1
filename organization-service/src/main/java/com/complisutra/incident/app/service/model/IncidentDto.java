package com.complisutra.incident.app.service.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Schema(
        name = "Incident",
        description = "Schema to hold Incident information"
)
public class IncidentDto implements Serializable {

    private Integer incidentID;

    private Integer organisationID;
    private Integer departmentID;
    private Integer branchID;

    // ================= NAME FIELDS =================

    private String organisationName;
    private String departmentName;
    private String branchName;
    private String processName;
    private String subProcessName;

    // ================= CATEGORY =================

    private String category;
    private String subCategory;

    // ================= PROCESS / RISK =================

    private Integer riskID;
    private Integer processID;
    private Integer subProcessID;

    // ================= BASEL =================

    private String level1_basel_business_line;
    private String level2_basel_business_line;

    // ================= EVENT CATEGORY =================

    private String level1EventCategory;
    private String level2EventCategory;

    // ================= INCIDENT DETAILS =================

    private String descriptionOfTheIncident;

    private LocalDateTime dateOfDetectionOfTheIncident;

    private String insuranceOtherRecoveries;

    private String actionTaken;

    private String longTermAction;

    private LocalDateTime dateOfReporting;

    private String rootCauseOfEvent;

    // ================= LOSS DETAILS =================

    private BigDecimal actualLoss;

    private BigDecimal nearMissEvent;

    private BigDecimal estimatedLossAmount;

    private BigDecimal netActualLoss;

    private BigDecimal netActualLossWithInsurance;

    // ================= USER / APPROVAL =================

    private String identifier;

    private String approver;

    private String contributingFactorReason;

    private String creatorNotes;

    private String validatorNotes;

    private String approverNotes;

    private String rejectorNotes;

    // ================= WORKFLOW =================

    private String status;

    private String currentRole;

    private String workflowStage;

    private String incidentSerialNo;

    private boolean active;

    // ================= AUDIT =================

    private LocalDateTime createdAt;

    private String createdBy;

    // ================= FILES / CHECKLIST =================

    private List<String> evidenceUpload;

    private List<String> remediationSuggestion;

    private List<String> investigationChecklist;

    // ================= TEXT FIELDS =================

    private String similarPastIncidents;

    private Map<String, Object> impactAssessment;
}