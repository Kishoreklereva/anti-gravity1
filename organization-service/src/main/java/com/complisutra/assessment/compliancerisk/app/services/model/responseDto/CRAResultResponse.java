package com.complisutra.assessment.compliancerisk.app.services.model.responseDto;

import com.complisutra.assessment.operationalrisk.app.services.model.responseDto.RCSAResultResponse;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class CRAResultResponse {
    private String type;

    private BigDecimal residualRisk;

    private String interpretation;

    private String name;

    private List<CRAResultResponse> craResultResponse;

}

