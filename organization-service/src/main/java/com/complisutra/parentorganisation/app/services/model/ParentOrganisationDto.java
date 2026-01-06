package com.complisutra.parentorganisation.app.services.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * @author payal bopche
 */

@Data
@Schema(
        name = " Parent Organisation",
        description = "Schema to hold Organisation information"
)
public class ParentOrganisationDto extends BaseDTO {


    @Schema(
            description = "Organisation ID", example = "0"
    )
    private int organisationID;

    @NotEmpty(message = "Organisation name can not be a null or empty")
    @Pattern(
    		regexp = "^[a-zA-Z0-9.,\\s\"'-@#&$%()!*]+$",
            message = "Organisation name can only contain letters, digits, fullStop, commas, and spaces"
    )
    @Schema(
            description = "Organisation Name", example = "ABC Group"
    )
    private String organisationName;

    @NotEmpty(message = "GST number can not be a null or empty")
    @Schema(
            description = "GST Number for Organisation", example = "CTXXX53XXX"
    )
    private String gstNumber;

    //@NotEmpty(message = "PAN number can not be a null or empty")
    @Schema(
            description = "PAN Number for Organisation", example = "CTBFU3535E"
    )
    @Pattern(
            regexp = "^[a-zA-Z0-9]+$",
            message = "Parent Organisation can only contain letters, digits, fullStop, commas, and spaces"
    )
    private String panNumber;

    @NotEmpty(message = "Organisation address can not be a null or empty")
    @Schema(
            description = "Organisation Address for Organisation", example = "ABC office address"
    )

    private String  organisationAddress;

    //@NotEmpty(message = "Organisation address can not be a null or empty")
    @Schema(
            description = "Organisation Logo for Organisation", example = "image path"
    )
    private String organisationLogo;

    @Schema(
            description = "active or inactive Organisation", example = "false"
    )
    private boolean isActive;

    //@NotEmpty(message = "Type of industry can not be a null or empty")
    @Schema(
            description = "Type of Organisation for Organisation", example = "bank/non-bank/fintech/others"
    )
    private String typeOfOrganisation;

    //@NotEmpty(message = "Company identification number can not be a null or empty")
    @Schema(
            description = "Company identification number for Organisation", example = "ABC123"
    )
    @Pattern(
            regexp = "^[a-zA-Z0-9]+$",
            message = "Parent Organisation can only contain letters, digits, fullStop, commas, and spaces"
    )
    private String cinNumber;

    //@NotEmpty(message = "Regulated by can not be a null or empty")
    @Schema(
            description = "Organisation regulated by", example = "RBI/SEBI"
    )
    private String supervisoryAuthority;

    //@NotEmpty(message = "Type of license can not be a null or empty")
    @Schema(
            description = "Organisation Type of License", example = ""
    )
    private String typeOfAuthorisation;

    //@NotEmpty(message = "Organisation address can not be a null or empty")
    @Schema(
            description = "Any specific regulatory condition for Organisation", example = ""
    )
    private String anySpecificRegulatoryCondition;
}
