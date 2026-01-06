package com.complisutra.assessment.scenario.app.service.model.responseDto;

import com.complisutra.common.model.PaginationResponse;
import lombok.Data;

@Data
public class ScenarioStatusResponse {
    private PaginationResponse draftScenario;
    private PaginationResponse submittedScenario;
    private PaginationResponse assessedScenario;
    private PaginationResponse approvedScenario;
}
