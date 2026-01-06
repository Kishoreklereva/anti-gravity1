package com.complisutra.user.app.services.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author payal bopche
 */

@Data
@Schema(
        name = "UserRoleMapping",
        description = "Schema to hold user roles"
)
public class UserRoleMappingDto extends BaseDTO {

    @Schema(
            description = "User ID", example = "0"
    )
    private int userID;

    @Schema(
            description = "Role Array", example = "[1,2,3]"
    )
    private int[] roles;
}
