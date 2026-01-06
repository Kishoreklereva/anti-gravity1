package com.complisutra.krikci.app.service.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class KriResponseDto {
    private int kriID;
    private String description;
    private String owner;
    private int organisationID;
    private int departmentID;
    private String type;
    private String riskCategory;
    private int processID;
    private String processName;
    private Integer riskID;
    private Integer circularID;
    private String  circularName;
    private Integer regulationID;
    private String regulationName;
    private Integer subProcessID;
    private String subProcessName;
    private String organisationName;
    private String departmentName;
    private String unit;
    private Integer value;
    private String currency;
    private String frequency;
    private Integer minValue;
    private Integer maxValue;
    private Integer innerThreshold;
    private Integer outerThreshold;
    private Integer kriValue;
    private String kriValueIndicator;
    private String executionProcess;
    private String interpretation;
    private String legend;
    private String trend;
    private String status;
    private String comment;
    private String accepterRejectComment;
    private String approverRejectComment;
    private String kriSerialNo;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
