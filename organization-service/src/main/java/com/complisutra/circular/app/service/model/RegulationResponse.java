package com.complisutra.circular.app.service.model;

import com.complisutra.process.app.services.model.responseDto.AttachmentResponse;
import com.complisutra.risk.app.service.model.RiskResponseDto;
import jakarta.persistence.Column;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RegulationResponse {
    private int regulationID;
    private String regulationDescription;
//    List<AttachmentResponse> attachmentPath = new ArrayList<>();
    private List<RiskResponseDto> risks = new ArrayList<>();
}
