package com.complisutra.assessment.scenario.app.service.model.responseDto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ScenarioResultResponse {
    private BigDecimal predictedFutureLoss;
    private BigDecimal standardDeviation;
    private BigDecimal var;
    private BigDecimal diversificationBenefit;
    private BigDecimal adjustedCapitalCharge;

    List<BusinessLinesRiskWt> businessLinesRiskWts = new ArrayList<>();

}
