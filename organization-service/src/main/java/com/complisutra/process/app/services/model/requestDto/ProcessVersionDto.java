package com.complisutra.process.app.services.model.requestDto;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Data;


@Data
public class ProcessVersionDto extends BaseDTO {
    private int processID;
    private String processName;
    private String processOwner;
    private String processVersion;
    private String deltaNotes;
    private String approverNotes;
    private int parentProcessID;
}
