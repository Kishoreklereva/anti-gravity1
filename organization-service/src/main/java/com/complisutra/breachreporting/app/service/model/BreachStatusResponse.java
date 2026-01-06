package com.complisutra.breachreporting.app.service.model;

import com.complisutra.common.model.PaginationResponse;
import lombok.Data;

@Data
public class BreachStatusResponse {
    private PaginationResponse createdBreach;
    private PaginationResponse acceptedBreach;
    private PaginationResponse draftedBreach;
    private PaginationResponse approvedBreach;
    private PaginationResponse rejectedBreach;
    private PaginationResponse SumOfRemediatedAndAccepted;
    private PaginationResponse SumOfCreatedAndApprovedRejected;
}
