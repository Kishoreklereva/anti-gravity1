package com.complisutra.process.app.services.model.responseDto;

import com.complisutra.common.fileUpload.model.BaseDTO;
import com.complisutra.process.app.services.model.requestDto.SubProcessDto;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ProcessResponseDto extends BaseDTO {
    private int processID;
    private String processSerialNo;
    private String processName;
    private int organisationID;
    private int departmentID;
    private int parentProcessID;
    private String process_owner;
    private String status;
    private String deltaNotes;
    private String productName;
    private String approverNotes;
    private String level1_basel_business_line;
    private String level2_basel_business_line;
    private String organisationName;
    private String departmentName;
    private String circularName;
    private List<SubProcessDto> subProcessList;
    List<String> attachmentPath = new ArrayList<>();
    List<String> processSerialNos = new ArrayList<>();
    List<Integer> products= new ArrayList<>();
}
