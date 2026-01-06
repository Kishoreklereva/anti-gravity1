package com.complisutra.assessment.operationalrisk.app.services.model.requestDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(
        name = "RiskControlMatrixRisk",
        description = "Schema to hold RiskControlMatrixRisk  information"
)
public class RiskControlMatrixRiskDto {
    private int riskControlMatrixRiskID;
    private int riskID;
    private String riskProbability;
    private String riskSeverity;
    private String riskVelocity;
    private String level1BaselBusinessLine;
    private String level2BaselBusinessLine;
    private String level1EventCategory;
    private String level2EventCategory;
    private String riskDescription;
    private String riskOwner;
    private String frequency;
    private String riskNumber;
    private int riskControlMatrixID;
    private int processID;
    private String notes;
    private List<RiskControlMatrixControlDto> controls = new ArrayList<>();

}
