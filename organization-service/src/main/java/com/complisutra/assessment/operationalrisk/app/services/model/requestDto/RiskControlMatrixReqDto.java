package com.complisutra.assessment.operationalrisk.app.services.model.requestDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(
        name = "RiskControlMatrix",
        description = "Schema to hold RiskControlMatrix  information"
)
public class RiskControlMatrixReqDto {
    private int riskControlMatrixID;
    private int organisationID;
    private int productID;
    private int processID;
    private String attachmentPath;
    private LocalDateTime timeline;
    private int departmentID;
    private String status;
    private LocalDateTime assessmentInitiation;
    private LocalDateTime assessmentPerformedOn;
    private LocalDateTime assessmentStartYear;
    private LocalDateTime assessmentEndYear;
    private String notes;
    private String rejectionNotes;
    private String approverNotes;
    private List<RiskControlMatrixRiskDto> risks = new ArrayList<>();

}
