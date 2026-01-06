package com.complisutra.risk.app.service.model;
import com.complisutra.common.fileUpload.model.BaseDTO;
import com.complisutra.control.app.service.model.ControlResponseDto;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RiskResponseDto extends BaseDTO {
    private int riskID;
    private int processID;
    private int subProcessID;
    private int circularID;
    private int regulationID;
    private int riskMappingID;
    private String level1BaselBusinessLine;
    private String level2BaselBusinessLine;
    private String level1EventCategory;
    private String level2EventCategory;
    private String riskDescription;
    private String riskCategory;
    private String riskSubCategory;
    private String riskNumber;
    private String riskOwner;
//    private String riskWeightage;
    private String frequency;
//    private String internalActivityMapping;
    private String riskProbability;
    private String riskSeverity;
//    private String inherentRiskRating;
//    private String residualRiskCategory;
//    private String residualRiskRating;
//    private String financialReportingAssertions;
    private String processName;
    private String circularName;
    private String subProcessName;
    private String regulationDescription;
    private List<ControlResponseDto> controls = new ArrayList<>();
}
