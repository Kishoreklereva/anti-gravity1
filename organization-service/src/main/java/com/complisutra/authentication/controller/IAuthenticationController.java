package com.complisutra.authentication.controller;

import com.complisutra.authentication.model.JwtRequest;
import com.complisutra.authentication.model.JwtResponse;
import com.complisutra.authentication.model.UserConfirmPassword;
import com.complisutra.authentication.model.UserForgetPassword;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.user.app.services.model.UserProfileDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author payal bopche
 */

@Tag(
        name = "User Authentication API",
        description = "User Authentication api for correct user identification"
)
@RequestMapping(path="${complisutra.api.url}/v1/authentication", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IAuthenticationController {

    @Operation(
            summary = "user authentication ",
            description = "REST API to for user identification"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid Credentials"
            ),
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Request body is not correct"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
                    )
            )
    }
    )
    @PostMapping
    public ResponseEntity<ComplisutraApiResponse> authentication(@Valid @RequestBody JwtRequest jwtRequest) throws ComplisutraException;


    @Operation(
            summary = "user forget password ",
            description = "REST API to for forget password"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid Credentials"
            ),
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Request body is not correct"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
                    )
            )
    }
    )
    @PostMapping("/forgetPassword")
    public ResponseEntity<ComplisutraApiResponse> forgetPassword(@Valid @RequestBody UserForgetPassword userForgetPassword) throws ComplisutraException;


    @Operation(
            summary = "user confirm password ",
            description = "REST API to for confirm password"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid Credentials"
            ),
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Request body is not correct"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
                    )
            )
    }
    )
    @PostMapping("/confirmPassword")
    public ResponseEntity<ComplisutraApiResponse> confirmPassword(@Valid @RequestBody UserConfirmPassword userConfirmPassword) throws ComplisutraException;
}
