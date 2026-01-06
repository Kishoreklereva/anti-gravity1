package com.complisutra.circular.app.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Data;

@Data
public class CircularVersionDto extends BaseDTO {
    private int circularID;
    private String circularName;
    private String circularOwner;
    private String circularVersion;
    private String deltaNotes;
    private String approverNotes;
    private int parentCircularID;
}
