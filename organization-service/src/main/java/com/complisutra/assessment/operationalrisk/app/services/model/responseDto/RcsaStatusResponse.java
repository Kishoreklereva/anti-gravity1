package com.complisutra.assessment.operationalrisk.app.services.model.responseDto;

import com.complisutra.common.model.PaginationResponse;
import lombok.Data;

@Data
public class RcsaStatusResponse {
    private PaginationResponse draftRCSA;
    private PaginationResponse publishedRCSA;
    private PaginationResponse assessedRCSA;
    private PaginationResponse approvedRCSA;
    private PaginationResponse SumOfDraftAndPublished;
}
