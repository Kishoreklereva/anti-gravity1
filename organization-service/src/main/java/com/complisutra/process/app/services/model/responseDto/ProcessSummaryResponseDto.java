package com.complisutra.process.app.services.model.responseDto;

import com.complisutra.risk.app.service.model.RiskResponseDto;
import com.complisutra.control.app.service.model.ControlResponseDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class ProcessSummaryResponseDto {
    private String organisationName;
    private String departmentName;
    private int organisationID;
    private int departmentID;
    private int processID;
    private int circularID;
    private String productName;
    private String processSerialNo;
    private String processName;
    private String process_owner;
    private String status;
    private String deltaNotes;
    private String approverNotes;
    private String circularName;
    private String parentProcessID;
    private String level1_basel_business_line;
    private String level2_basel_business_line;
    private List<SubProcessResponse> subProcessList;
    private List<AttachmentResponse> processAttachments = new ArrayList<>();
    private List<RiskResponseDto> risks = new ArrayList<>();
//    private Integer products;
    List<Integer> products= new ArrayList<>();
}
