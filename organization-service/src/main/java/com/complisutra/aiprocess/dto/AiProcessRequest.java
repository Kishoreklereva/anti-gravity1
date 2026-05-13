package com.complisutra.aiprocess.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AiProcessRequest {

    // Entire payload coming from AI/Frontend
    private Object data;

    // success / failure status
    private String status;
}