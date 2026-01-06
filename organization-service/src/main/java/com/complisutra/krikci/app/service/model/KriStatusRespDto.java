package com.complisutra.krikci.app.service.model;

import com.complisutra.common.model.PaginationResponse;
import lombok.Data;

@Data
public class KriStatusRespDto {
    private PaginationResponse draftKri;
    private PaginationResponse publishedKri;
    private PaginationResponse acceptedKri;
    private PaginationResponse approvedKri;
}