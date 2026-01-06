package com.complisutra.krikci.app.service.model;

import lombok.Data;

@Data
public class KriInterpretationDto {
    private Integer kriValue;
    private String kriValueIndicator;
    private String executionProcess;
    private String interpretation;
    private String legend;
    private String trend;
}
