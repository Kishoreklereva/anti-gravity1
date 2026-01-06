package com.complisutra.authentication.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(
        name = "JwtRequest",
        description = "Schema to hold Jwt request information"
)
public class JwtRequest implements Serializable {

    @NotEmpty(message = "user name can not be a null or empty")
    @Schema(
            description = "User Name", example = "ABC123"
    )
    private String userName;

    @NotEmpty(message = "password can not be a null or empty")
    @Schema(
            description = "Password", example = "SEC!@#"
    )
    private String password;

}
