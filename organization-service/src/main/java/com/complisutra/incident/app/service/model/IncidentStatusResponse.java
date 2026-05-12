package com.complisutra.incident.app.service.model;

import com.complisutra.common.model.PaginationResponse;
import lombok.Data;

@Data
public class IncidentStatusResponse {

    // ================= CREATOR =================
    private PaginationResponse draftIncident;

    private PaginationResponse createdIncident;

    private PaginationResponse validatedIncident;

    private PaginationResponse approvedIncident;

    private PaginationResponse revalidatedIncident;
}