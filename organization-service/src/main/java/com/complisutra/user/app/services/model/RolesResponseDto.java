package com.complisutra.user.app.services.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Data;

/**
 * @author payal bopche
 */

@Data
public class RolesResponseDto extends BaseDTO {
    
    private int roleID;

    private String roleName;

    private String roleDescription;

    private String roleGroup;
}
