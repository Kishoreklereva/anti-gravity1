package com.complisutra.breachreporting.app.service.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(
        name = "Breach",
        description = "Schema to hold breach information"
)
public class BreachRequestDto{
    @Schema(
            description = "breach ID ", example = "0"
    )
    private Integer breachID;

    @Schema(
            description = "breach owner ", example = "0"
    )
    private String breachOwner;

    @Schema(
            description = "organisationID", example = "1"
    )
    private Integer organisationID;

    @Schema(
            description = "type for Organisation ", example = "Department"
    )
    private String organisationType;

    @Schema(
            description = "internal Business Line", example = "ABC"
    )
    private String internalBusinessLine;

    @Schema(
            description = "date of breach", example = "30/08/1999"
    )
    private LocalDateTime dateOfBreach;

//    @Schema(
//            description = "date of breach", example = "30/08/1999"
//    )
//    private LocalDateTime timeOfBreach;


    @Schema(
            description = "reported date of breach", example = "30/08/1999"
    )
    private LocalDateTime reportedDate;

    @Schema(
            description = "source of breach", example = "30/08/1999"
    )
    private String sourceOfBreach;

    @Schema(
            description = "leve1 Risk Category", example = "Abc"
    )
    private String level1RiskCategory;
    @Schema(
            description = "leve2 Risk Category", example = "Abc"
    )
    private String level2RiskCategory;

    @Schema(
            description = "brief description", example = "Abc"
    )
    private String briefDescription;

    @Schema(
            description = "detailed description", example = "Abc"
    )
    private String detailedDescription;

    @Schema(
            description = "regulation Policy", example = "Abc"
    )
    private String regulationPolicy;

    @Schema(
            description = "category", example = "Abc"
    )
    private String category;

    @Schema(
            description = "severity", example = "Abc"
    )
    private String severity;

    @Schema(
            description = "actualLoss", example = "Abc"
    )
    private String actualLoss;

    @Schema(
            description = "estimatedLoss", example = "Abc"
    )
    private String estimatedLoss;

    @Schema(
            description = "non Financial Impact", example = "Abc"
    )
    private String nonFinancialImpact;

    @Schema(
            description = "root Cause", example = "Abc"
    )
    private String rootCause;

    @Schema(
            description = "contributing Factor", example = "Abc"
    )
    private String contributingFactor;

    @Schema(
            description = "creatorComment", example = "Abc"
    )
    private String creatorComment;

    @Schema(
            description = "acceptorComment", example = "Abc"
    )
    private String acceptorComment;
    @Schema(
            description = "remediaterComment", example = "Abc"
    )
    private String remediatorComment;
    @Schema(
            description = "approverComment", example = "Abc"
    )
    private String approverComment;

    @Schema(
            description = "rejector Comment", example = "Abc"
    )
    private String rejectorComment;

    @Schema(
            description = "status", example = "CREATED"
    )
    private String status;


    @Schema(
            description = "breach attachment path ", example = "username_11_08_2029_abc.png"
    )
    private String breachAttachmentPath;


    @Schema(
            description = "riskID", example = "1"
    )
    private Integer riskID;


    @Schema(
            description = "riskMappingID", example = "1"
    )
    private Integer riskMappingID;
}
