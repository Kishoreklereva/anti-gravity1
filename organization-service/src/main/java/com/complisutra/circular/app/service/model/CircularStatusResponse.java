package com.complisutra.circular.app.service.model;

import com.complisutra.common.model.PaginationResponse;
import lombok.Data;

@Data
public class CircularStatusResponse {
    private PaginationResponse draftCirculars;
    private PaginationResponse submittedCirculars;
    private PaginationResponse approvedCirculars;
}
