package com.complisutra.circular.app.service.model;

import com.complisutra.process.app.services.model.responseDto.AttachmentResponse;
import com.complisutra.risk.app.service.model.RiskResponseDto;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CircularSummaryResponseDto {
    private int circularID;
    private String circularName;
    private int groupCircularID;
    private boolean isActive;
    private String externalRegulations;
    private String briefAboutIt;
    private String issuingAuthority;
    private String circularNo;
    private String internalPolicy;
    private String  circularStatus;
    private int organisationID;
//    private int departmentID;
    private int themeID;
    private String newCircularDate;
    private int parentCircularID;
    private String creatorNotes;
    private String validatorNotes;
    private String circularSerialNo;
    private String productName;
    private String organisationName;
    private String groupCircularName;
//    private String departmentName;
    private String themeName;
    private List<RegulationResponse> regulations;
    private List<RiskResponseDto> risks = new ArrayList<>();
    private List<AttachmentResponse> circularAttachments = new ArrayList<>();
    List<Integer> products= new ArrayList<>();
    private String createdBy;

}
