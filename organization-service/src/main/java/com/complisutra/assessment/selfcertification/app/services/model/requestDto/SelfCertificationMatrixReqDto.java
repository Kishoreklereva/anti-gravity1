package com.complisutra.assessment.selfcertification.app.services.model.requestDto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class SelfCertificationMatrixReqDto {

    private int selfCertificationMatrixID;

    private int organisationID;

    private int departmentID;

    private int themeID;

    private int groupCircularID;

    private int circularID;

    private LocalDateTime timeline;

    private String status;

    private LocalDateTime assessmentInitiation;

    private LocalDateTime assessmentPerformedOn;

    private String notes;

    private String scSerialNo;

//    private boolean isActive;

    private LocalDateTime assessmentStartYear;

    private LocalDateTime assessmentEndYear;

    private String rejectionNotes;

    private String approverNotes;

    private List<SelfCertificationRiskDto> risks = new ArrayList<>();

}
