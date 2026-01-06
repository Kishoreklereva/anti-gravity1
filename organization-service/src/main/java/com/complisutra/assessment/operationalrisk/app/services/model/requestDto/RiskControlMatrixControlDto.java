package com.complisutra.assessment.operationalrisk.app.services.model.requestDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(
        name = "RiskControlMatrixControl",
        description = "Schema to hold RiskControlMatrixControl  information"
)
public class RiskControlMatrixControlDto {
    private int riskControlMatrixControlID;

    private int controlID;

    private String controlDescription;

    private String controlOwner;

    private String controlFrequency;

    private String levelOfAutomation;

    private String levelOfDetection;

    private String levelOfReview;

    private String cosoComponent;

    private String controlNumber;

    private Integer performanceOfControl;

    private String controlCategory;

    private int riskControlMatrixRiskID;
}
