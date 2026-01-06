package com.complisutra.user.app.services.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data

@Schema( name = "Role",
        description = "Schema to hold role information")

public class RoleRequestDto implements Serializable {

    @Schema(
            description = "role ID", example = "0"
    )
    private int roleID;
    @Schema(
            description = "role name", example = "Process"
    )
    private String roleName;
    @Schema(
            description = "role Description", example = "Process creator"
    )
    private String roleDescription;

    @Schema(
            description = "role Group", example = "Process creator"
    )
    private String roleGroup;
}
