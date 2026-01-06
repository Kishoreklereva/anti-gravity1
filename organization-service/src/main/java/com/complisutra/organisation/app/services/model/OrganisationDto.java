package com.complisutra.organisation.app.services.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(
        name = "Organisation",
        description = "Schema to hold Organisation  information"
)
public class OrganisationDto extends BaseDTO {

    @Schema(
            description = "Organisation ID", example = "0"
    )
    private int organisationID;

    @NotEmpty(message = "Organisation  name can not be a null or empty")
    @Schema(
            description = "Organisation  Name", example = "Corporate Loan"
    )
    @Pattern(
       		regexp = "^[a-zA-Z0-9.,\\s\"'-@#&$%()!*]+$",
            message = "Name can only contain letters, digits,hyphen, fullStop, commas, and spaces"
    )
    private String organisationName;


    @NotEmpty(message = "Organisation type can not be a null or empty")
    @Schema(
            description = "type for Organisation ", example = "Department"
    )
    private String organisationType;


    @Schema(
            description = "active or inactive Organisation", example = "true"
    )
    private boolean isActive;

    @NotEmpty(message = "Organisation description can not be a null or empty")
    @Schema(
            description = "description of Organisation ", example = "Description"
    )
    @Pattern(
       		regexp = "^[a-zA-Z0-9.,\\s\"'-@#&$%()!*]+$",
            message = "Description can only contain letters, digits, full stop, commas,hyphen,double quotes,single quotes and spaces"
    )
    private String organizationDescription;


    @Schema(
            description = "business and activity  of Organisation ", example = "Description"
    )
    private String businessActivityAndVolume;

    @Schema(
            description = "nonCompliance Reported of Organisation ", example = "Description"
    )
    private String nonComplianceReported;

    @Schema(
            description = "employee Awareness of Organisation ", example = "Description"
    )
//    @Pattern(
//            regexp = "^[a-zA-Z0-9.,\\s-]+$",
//            message = "letters, digits, full stop, commas,hyphen and spaces are only allowed"
//    )
    private String employeeAwareness;

    @Schema(
            description = "risk In Product Or Process of Organisation ", example = "Description"
    )
//    @Pattern(
//            regexp = "^[a-zA-Z0-9.,\\s-]+$",
//            message = "letters, digits, full stop, commas,hyphen and spaces are only allowed"
//    )
    private String riskInProductOrProcess;


    @Schema(
            description = "automation Requirement of Organisation ", example = "Description"
    )
    private String automationRequirement;


    @NotNull(message = "Parent id can not be a null")
    @Schema(
            description = "parent id of Organisation", example = "0"
    )
    private int parentID;


    @NotNull(message = "parent OrganisationID can not be a null")
    @Schema(
            description = "parent Organisation Id of parent Organisation", example = "0"
    )
    private int parentOrganisationID;
//
//    @Schema(
//            description = " code of organisation ", example = "NGP614"
//    )
//    private String code ;

    @Schema(
            description = "region of organisation", example = "Nagpur"
    )
//    @Pattern(
//            regexp = "^[a-zA-Z,\\s-]+$",
//            message = "Invalid characters found. Only letters,commas, hyphens and spaces are allowed."
//    )
//    private String region;
//
//    @Schema(
//            description = " code of organisation ", example = "Finance"
//    )
//    private String category;
//
//    @Schema(
//            description = "region of organisation", example = "10"
//    )
//    private Integer size;

    private Integer revenue;

    private Integer expenditure;

    private Integer marketShare;

    private Integer technology;

    private Integer peopleAndProcess;

    private Integer legalAndRegulatory;

    private Integer externalComplications;

    private Integer marketAndReputation;

    private Integer estimateOfChanceOnEnterpriseImpact;

    private Integer totalEnterpriseRisk;


    private String interpretation;
    private Integer totalEnterpriseImpact;

//    private List<OrganisationDto> children = new ArrayList<>();

}
