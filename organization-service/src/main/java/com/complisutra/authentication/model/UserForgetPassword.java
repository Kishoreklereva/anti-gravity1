package com.complisutra.authentication.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(
        name = "UserForgetPassword",
        description = "Schema to hold User forget PassWord"
)
public class UserForgetPassword implements Serializable {

    @Schema(
            description = "User Name", example = "admin"
    )
    private String userName;
    @Schema(
            description = "User email", example = "abc@gmail.com"
    )
    private String email;
}
