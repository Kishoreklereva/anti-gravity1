package com.complisutra.assessment.scenario.app.service.model.responseDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BusinessLinesRiskWt {
    private String label;
    private BigDecimal income;
    private BigDecimal percentage;
    private BigDecimal capitalAllocation;
}
