package com.complisutra.assessment.compliancerisk.app.services.model.responseDto;

import com.complisutra.common.model.PaginationResponse;
import lombok.Data;
@Data
public class CRAStatusRespDto {
private PaginationResponse draftCRA;
private PaginationResponse publishedCRA;
private PaginationResponse assessedCRA;
private PaginationResponse approvedCRA;
private PaginationResponse SumOfDraftAndPublished;
}
