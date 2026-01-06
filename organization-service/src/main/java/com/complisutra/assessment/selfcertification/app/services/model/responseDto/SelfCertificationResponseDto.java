package com.complisutra.assessment.selfcertification.app.services.model.responseDto;

import com.complisutra.assessment.selfcertification.app.services.model.requestDto.SelfCertificationRiskDto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class SelfCertificationResponseDto {
    private int selfCertificationMatrixID;
    private int organisationID;
    private int departmentID;
    private int themeID;
    private String themeName;
    private int groupCircularID;
    private String groupCircularName;
    private int circularID;
    private String circularName;
    private String organisationName;
    private String departmentName;
    private LocalDateTime timeline;
    private String status;
    private LocalDateTime assessmentInitiation;
    private LocalDateTime assessmentPerformedOn;
    private String notes;
    private String scSerialNo;
    private boolean isActive;
    private LocalDateTime assessmentStartYear;
    private LocalDateTime assessmentEndYear;
    private String rejectionNotes;
    private String approverNotes;
    private List<SelfCertificationRiskDto> risks = new ArrayList<>();
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

}