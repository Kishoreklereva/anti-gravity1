package com.complisutra.aiprocess.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AiProcessResponse {

    private Long id;

    private String status;

    // Business process ID
    private String processId;

    // Business subprocess ID
    private String subProcessId;
}