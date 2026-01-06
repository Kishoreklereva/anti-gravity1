package com.complisutra.assessment.compliancerisk.app.services.model.requestDto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ComplianceRiskDto {
    private Integer complianceRiskControlMatrixRiskID;
    private Integer riskID;
    private Integer circularID;
//    private String riskProbability;
//    private String riskSeverity;
    private Integer onBusinessContinuity;
    private Integer penalties;
    private Integer legalAction;
    private Integer reputation;

    private Integer changeInRegulation;
    private Integer changeInBusiness;
    private Integer changeInProcess;
    private Integer externalPanelActionByRegulation;
    private Integer levelOfTrainingAndAwareness;

    private String level1BaselBusinessLine;
    private String level2BaselBusinessLine;
    private String level1EventCategory;
    private String level2EventCategory;
    private String riskDescription;
    private String frequency;
    private BigDecimal residualRisk;
    private String residualRiskInterpretation;
    private String notes;
    private String riskOwner;
    private String riskNumber;
    private int complianceRiskControlMatrixID;
    private List<ComplianceControlDto> controls = new ArrayList<>();
}
