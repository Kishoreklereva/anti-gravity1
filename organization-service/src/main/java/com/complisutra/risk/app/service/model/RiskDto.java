package com.complisutra.risk.app.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;


@Data
@Schema(
        name = " Risk",
        description = "Schema to hold Risk information"
)
public class RiskDto implements Serializable {
    @NotNull(message = "risk ID can not be a null")
    @Schema(
            description = "risk ID", example = "0"
    )
    private int riskID;

    @Schema(
            description = "process ID", example = "0"
    )
    private int processID;

    @Schema(
            description = "subProcess ID", example = "0"
    )
    private int subProcessID;

    @Schema(
            description = "risk weightage for Risk", example = "Reviews"
    )
    private int circularID;

    @Schema(
            description = "regulaton id", example = "0"
    )
    private int regulationID;


    @Schema(
            description = " Level-I Basel Business Line ", example = "Personal Loan Business"
    )
    private String level1BaselBusinessLine;

    @Schema(
            description = " Level-II Basel Business Line", example = "salary slip req "
    )
    private String level2BaselBusinessLine;

    @Schema(
            description = "Level-I Basel Event Category ", example = "ABC Group"
    )
    private String level1EventCategory;

    @Schema(
            description = "Level-2 Basel Event Category", example = "ABC Group"
    )
    private String level2EventCategory;

    @NotNull(message = "risk Description can not be a null")
    @Schema(
            description = "Description", example = "ABC Group"
    )
    private String riskDescription;

    @Schema(
            description = "risk Category for Risk", example = "Description"
    )
    private String riskCategory;

    @Schema(
            description = "risk sub Category for Risk", example = "cyberSecurity Risk"
    )
    private String riskSubCategory;

    @Schema(
            description = "risk Owner  for Risk", example = "monthly"
    )
    private String riskOwner;

    @Schema(
            description = "risk weightage for Risk", example = "Reviews"
    )
    private String frequency;
//
//    @Schema(
//            description = "risk weightage for Risk", example = "Reviews"
//    )
//    private String internalActivityMapping;

    @Schema(
            description = "risk weightage for Risk", example = "Reviews"
    )
    private String riskProbability;

    @Schema(
            description = "risk weightage for Risk", example = "Reviews"
    )
    private String riskSeverity;

//    @Schema(
//            description = "risk weightage for Risk", example = "Reviews"
//    )
//    private String inherentRiskRating;
//
//    @Schema(
//            description = "risk weightage for Risk", example = "Reviews"
//    )
//    private String residualRiskRating;

//    @Schema(
//            description = "risk weightage for Risk", example = "Reviews"
//    )
//    private String residualRiskCategory;
//
//    private String financialReportingAssertions;
//    private String riskWeightage;


//    @Schema(
//            description = "active or inactive Risk", example = "false"
//    )
//    private boolean isActive;

}
