package com.complisutra.aiprocess.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AiProcessResponse {

    private Long id;

    private String status;

    private String processId;

    private String subProcessId;

    private String departmentId;

    private String productId;

    // NEW: multiple risks
    private List<String> riskIds;
}