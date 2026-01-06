package com.complisutra.assessment.operationalrisk.app.services.model.responseDto;

import com.complisutra.assessment.operationalrisk.app.services.model.requestDto.RiskControlMatrixRiskDto;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class RcsaRespDto {
    private int riskControlMatrixID;
    private int organisationID;
    private int productID;
    private int processID;
    private String processName;
    private String productName;
    private String organisationName;
    private String departmentName;
    private String attachmentPath;
    private LocalDateTime timeline;
    private int departmentID;
    private String status;
    private String notes;
    private String rcsaSerialNo;
    private LocalDateTime assessmentInitiation;
    private LocalDateTime assessmentPerformedOn;
    private LocalDateTime assessmentStartYear;
    private LocalDateTime assessmentEndYear;
    private String rejectionNotes;
    private String approverNotes;
    private List<RiskControlMatrixRiskDto> risks = new ArrayList<>();
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
