package com.complisutra.dashboard.app.Model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
@Data
public class ResidualRisks {
    private String departmentName;

    private BigDecimal residualRisk;

    private String interpretation;
    
}
