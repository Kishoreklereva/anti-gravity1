package com.complisutra.control.app.service.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;


@Data
@Schema(
        name = " Control",
        description = "Schema to hold Control information"
)
public class ControlDto implements Serializable {
    @NotNull(message = "control ID can not be a null")
    @Schema(
            description = "control ID", example = "0"
    )
    private int controlID;
    @Schema(
            description = "risk ID", example = "0"
    )
    private int riskID;

//    @Schema(
//            description = "control Category", example = "ABC Group"
//    )
//    private String controlCategory;

    @NotNull(message = "control Description can not be a null")
    @Schema(
            description = "control Description for control", example = "Description"
    )
    private String controlDescription;

    @NotNull(message = "control Owner can not be a null")
    @Schema(
            description = "control Owner for control", example = "Owner"
    )
    private String controlOwner;

    @Schema(
            description = "control Frequency for Organisation", example = "monthly"
    )
    private String controlFrequency;

    @Schema(
            description = "Level of automation for Control", example = "Reviews"
    )
    private String levelOfAutomation;

    @Schema(
            description = "level of detection for Control", example = ""
    )
    private String levelOfDetection;

    @Schema(
            description = "level of Review for Control", example = ""
    )
    private String levelOfReview;

    @Schema(
            description = "coso Component for Control", example = ""
    )
    private String cosoComponent;

}
