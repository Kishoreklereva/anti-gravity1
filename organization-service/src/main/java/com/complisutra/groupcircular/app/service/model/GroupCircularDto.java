package com.complisutra.groupcircular.app.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(name = "Group Circular",
        description = "Schema to hold Group Circular information")
public class GroupCircularDto implements Serializable {

    @Schema(
            description = "Group Circular Id", example = "0"
    )
    private int groupCircularID;

    @NotEmpty(message = "Group Circular name can not be a null or empty")
    @Schema(
            description = "Group Circular Name", example = "ABC Group Circular"
    )
    private String groupCircularName;

    @Schema(
            description = "Group Circular Description", example = "Group Circular description"
    )
    private String groupCircularDescription;

    @Schema(
            description = "comments On Its Applicability To Business", example = "Catastrophic"
    )
    private String commentsOnItsApplicabilityToBusiness;

    @Schema(
            description = "legal Implications In Case Of NonCompliance ", example = "Catastrophic"
    )
    private String legalImplicationsInCaseOfNonCompliance;

    @Schema(
            description = "amount Of Financial Penalties On NonCompliance", example = "Catastrophic"
    )
    private String amountOfFinancialPenaltiesOnNonCompliance;

    @NotNull(message = "Theme id can not be a null")
    @Schema(
            description = "theme id", example = "0"
    )
    private int themeID;

    @NotNull(message = "scope can not be a null")
    @Schema(
            description = "scope", example = "Country/State"
    )
    private String scope;

    @Schema(
            description = "Is It Mandatory Group Circular", example = "False"
    )
    private boolean isMandatory;

    @NotNull(message = "Organisation id can not be a null")
    @Schema(
            description = "Organisation  ID", example = "0"
    )
    private int organisationID;


    @NotNull(message = "Department id can not be a null")
    @Schema(
            description = "Department  ID", example = "0"
    )
    private int departmentID;

}
