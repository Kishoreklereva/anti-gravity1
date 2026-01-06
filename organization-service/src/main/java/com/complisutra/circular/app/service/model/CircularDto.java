package com.complisutra.circular.app.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(name = "circular",
        description = "Schema to hold Circular information")
public class CircularDto implements Serializable  {

    @Schema(
            description = "Circular Id", example = "0"
    )
    private int circularID;

    @NotEmpty(message = "Circular name can not be a null or empty")
    @Schema(
            description = "Circular Name", example = "ABC Circular"
    )
    @Pattern(
       		regexp = "^[a-zA-Z0-9.,\\s\"'-@#&$%()!*]+$",
            message = "Circular name can only contain letters, digits, fullStop, commas,percent,hyphen,single and double quotes and spaces"

    )
    private String circularName;

    @NotNull(message = "group circular id can not be a null")
    @Schema(
            description = "group circular id", example = "0"
    )
    private int groupCircularID;

//    @Schema(
//            description = "active or inactive Circular", example = "false"
//    )
//    private boolean isActive;

//    @NotEmpty(message = "External Regulations can not be a Empty")
    @Schema(
            description = "External Regulations", example = "ABC Regulations"
    )
//    @Pattern(
//            regexp = "^[a-zA-Z0-9.,%*-+\\s\"'-]+$",
//            message = "invalid character input"
//    )
    private String externalRegulations;

//    @NotEmpty(message = "code description can not be a Empty")
    @Schema(
            description = "brief About It", example = "ABC description"
    )
    private String briefAboutIt;

    @Schema(
            description = "Issuing Authority", example = "Issuing Authority"
    )
    private String issuingAuthority;

//    @NotEmpty(message = "Circular No can not be a Empty")
    @Schema(
            description = "Circular No", example = "CircularNo"
    )
    private String circularNo;

//    @NotEmpty(message = "Internal Policy No can not be a Empty")
    @Schema(
            description = "Internal Policy", example = "Internal Policy"
    )
    private String internalPolicy;


    @Schema(
            description = "circular Status", example = "Draft"
    )
    private String  circularStatus;


    @Schema(
            description = "Organisation  ID", example = "0"
    )
    private int organisationID;

//    @Schema(
//            description = "department  ID", example = "0"
//    )
//    private int departmentID;

    @Schema(
            description = "new circular date", example = ""
    )
    private String newCircularDate;

    @Valid
//    @NotNull(message = "regulations can not be a null")
    private List<RegulationDto> regulations;

    List<String> attachmentPath = new ArrayList<>();


    private int parentCircularID;

    @Schema(
            description = "Creator Notes", example = "Creation Notes"
    )
    private String creatorNotes;

    @Schema(
            description = "Validator Notes", example = "validation Notes"
    )
    private String validatorNotes;
    private String productName;
    private String organisationName;
    List<Integer> products= new ArrayList<>();
}
