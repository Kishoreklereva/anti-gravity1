package com.complisutra.assessment.operationalrisk.app.services.model.responseDto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class RCSAResultResponse {
    private String type;

    private BigDecimal residualRisk;

    private String interpretation;

    private String name;

    private List<RCSAResultResponse> rcsaResultResponse;

}
