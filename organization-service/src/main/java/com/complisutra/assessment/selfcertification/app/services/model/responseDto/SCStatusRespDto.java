package com.complisutra.assessment.selfcertification.app.services.model.responseDto;

import com.complisutra.common.model.PaginationResponse;
import lombok.Data;

@Data
public class SCStatusRespDto {
    private PaginationResponse draftSC;
    private PaginationResponse publishedSC;
    private PaginationResponse assessedSC;
    private PaginationResponse approvedSC;
}
