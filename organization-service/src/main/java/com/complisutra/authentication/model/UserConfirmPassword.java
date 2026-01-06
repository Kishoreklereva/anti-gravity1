package com.complisutra.authentication.model;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(
        name = "UserConfirmPassword",
        description = "Schema to hold Users confirm PassWord"
)
public class UserConfirmPassword implements Serializable {

    @Schema(
            description = "User name", example = "admin"
    )
    private String userName;
    @Schema(
            description = "current Password", example = "nzp21A"
    )
    private String currentPassword;
    @Schema(
            description = "User entered new password", example = "MiMi@123"
    )
    private String newPassWord;

}
