package com.complisutra.assessment.compliancerisk.app.services.model.requestDto;
import lombok.Data;

@Data
public class ComplianceControlDto {
    private Integer complianceRiskControlMatrixControlID;
    private int controlID;
    private String controlDescription;
    private String controlOwner;
    private String controlFrequency;
    private String cosoComponent;
    private String levelOfAutomation;
    private String levelOfDetection;
    private String levelOfReview;
    private String controlNumber;
    private Integer performanceOfControl;
    private String controlCategory;
    private Integer complianceRiskControlMatrixRiskID;

}
