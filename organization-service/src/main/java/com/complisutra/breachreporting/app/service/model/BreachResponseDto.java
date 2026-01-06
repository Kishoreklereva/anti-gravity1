package com.complisutra.breachreporting.app.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BreachResponseDto extends BaseDTO {
    private Integer breachID;
    private String breachOwner;
    private String internalBusinessLine;

    private Integer organisationID;

    private String organisationType;
    private LocalDateTime dateOfBreach;
    private LocalDateTime reportedDate;
    private String sourceOfBreach;
    private String level1RiskCategory;

    private String level2RiskCategory;

    private String briefDescription;

    private String detailedDescription;

    private String regulationPolicy;

    private String category;

    private String severity;

    private String actualLoss;

    private String estimatedLoss;

    private String nonFinancialImpact;

    private String rootCause;

    private String contributingFactor;

    private String creatorComment;

    private String acceptorComment;

    private String remediatorComment;

    private String approverComment;

    private String rejectorComment;

    private String status;

    private String breachAttachmentPath;

    private Integer riskID;

    private Integer riskMappingID;

    private Integer deptParentID;
    private Integer branchParentID;

//    private LocalDateTime completionDate;

    private String breachSerialNumber;

    private String riskDescription;

    private Integer subProcessID;

    private Integer regulationID;

    private String subProcessName;

    private String regulationName;

    private String organisationName;

    private String departmentName;

    private String branchName;

    private String riskType;
}
