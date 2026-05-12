package com.complisutra.incident.app.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class IncidentResponseDto extends BaseDTO {

    private Integer incidentID;

    private Integer organisationID;
    private Integer departmentID;
    private Integer branchID;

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

    private LocalDateTime dateOfReporting;

    private String insuranceOtherRecoveries;

    private String actionTaken;

    private String longTermAction;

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

    private boolean isActive;

    private String incidentSerialNo;

    // ================= NAME FIELDS =================

    private String organisationName;

    private String departmentName;

    private String branchName;

    private String processName;

    private String subProcessName;

    // ================= FILE / CHECKLIST =================

    private List<String> evidenceUpload;

    private List<String> remediationSuggestion;

    private List<String> investigationChecklist;

    // ================= TEXT FIELDS =================

    private String similarPastIncidents;

    private String impactAssessment;
}