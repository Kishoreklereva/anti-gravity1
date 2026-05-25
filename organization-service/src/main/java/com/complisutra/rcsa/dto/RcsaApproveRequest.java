package com.complisutra.rcsa.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RcsaApproveRequest {

    private String processId;

    private String departmentId;

    private String productId;

    private BigDecimal residualRisk;

    private String residualRiskInterpretation;

    private String interpretation;

    private String approvedBy;
}