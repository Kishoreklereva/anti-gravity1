package com.complisutra.control.app.service.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class RiskControlMappingResponseDto {
    private String controlNumber;
    private String controlDescription;
    private String controlOwner;
    private String riskDescription;
}
