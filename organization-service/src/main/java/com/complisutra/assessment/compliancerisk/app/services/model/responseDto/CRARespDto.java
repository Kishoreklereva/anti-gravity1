package com.complisutra.assessment.compliancerisk.app.services.model.responseDto;

import com.complisutra.assessment.compliancerisk.app.services.model.requestDto.ComplianceRiskDto;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class CRARespDto {
    private int complianceRiskControlMatrixID;
    private int organisationID;
    private int departmentID;
    private int productID;
    private int themeID;
    private String themeName;
    private int groupCircularID;
    private String groupCircularName;
    private int circularID;
    private String circularName;
    private String organisationName;
    private String departmentName;
    private String attachmentPath;
    private LocalDateTime timeline;
    private String status;
    private LocalDateTime assessmentInitiation;
    private LocalDateTime assessmentPerformedOn;
    private String notes;
    private String craSerialNo;
    private String organisationResidualRisk;
    private String organisationResidualRiskInterpretation;
//    private boolean isActive;
    private LocalDateTime assessmentStartYear;
    private LocalDateTime assessmentEndYear;
    private String rejectionNotes;
    private String approverNotes;
    private List<ComplianceRiskDto> risks = new ArrayList<>();

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}