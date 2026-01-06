package com.complisutra.process.app.services.model.responseDto;

import java.util.ArrayList;
import java.util.List;

import com.complisutra.risk.app.service.model.RiskResponseDto;
import lombok.Data;

@Data
public class SubProcessResponse {

    private int subProcessID;

    private String subProcessName;

    private String subProcessOwner;

//    private String notes;

    List<AttachmentResponse> attachmentPath = new ArrayList<>();
    private List<RiskResponseDto> risks = new ArrayList<>();
}
