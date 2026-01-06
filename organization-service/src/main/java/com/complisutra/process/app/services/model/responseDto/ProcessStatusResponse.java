package com.complisutra.process.app.services.model.responseDto;

import com.complisutra.common.model.PaginationResponse;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
public class ProcessStatusResponse {
    private PaginationResponse draftProcesses;
    private PaginationResponse submittedProcesses;
    private PaginationResponse approvedProcesses;
}
