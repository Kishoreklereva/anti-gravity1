package com.complisutra.incident.app.service.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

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
    private String category;
    private String subCategory;

    private Integer riskID;

    private Integer processID;

    private Integer subProcessID;

    private String level1_basel_business_line;

    private String level2_basel_business_line;

    private String level1EventCategory;

    private String level2EventCategory;

    private  String descriptionOfTheIncident;

    private LocalDateTime dateOfDetectionOfTheIncident;

    private String insuranceOtherRecoveries;

    private  String actionTaken;

    private  String longTermAction;

    private LocalDateTime dateOfReporting;

    private String rootCauseOfEvent ;

    private BigDecimal actualLoss;

    private BigDecimal nearMissEvent;

    private BigDecimal estimatedLossAmount;

    private BigDecimal netActualLoss;

    private BigDecimal netActualLossWithInsurance;

    private String identifier;

    private String approver;

    private String contributingFactorReason;

    private String creatorNotes;

    private String validatorNotes;

    private String approverNotes;

    private String rejectorNotes;
    private String status;

//    private boolean isActive;

    private String incidentSerialNo;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false, updatable = false)
    private String createdBy;

}
