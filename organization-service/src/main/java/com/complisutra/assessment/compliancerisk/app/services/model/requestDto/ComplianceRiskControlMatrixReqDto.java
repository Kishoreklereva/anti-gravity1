package com.complisutra.assessment.compliancerisk.app.services.model.requestDto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class ComplianceRiskControlMatrixReqDto {
    private int complianceRiskControlMatrixID;

    private int organisationID;

    private int departmentID;

    private int productID;

    private int themeID;

    private int groupCircularID;

    private int circularID;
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

}
