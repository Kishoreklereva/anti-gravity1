package com.complisutra.theme.rest;


import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.theme.app.services.model.ThemeDto;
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

@Tag(
        name = "CRUD REST APIs for Theme in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Theme details"
)
@RequestMapping(path = "${complisutra.api.url}/v1/theme", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IThemeRest {

    @Operation(
            summary = "Create Theme REST API",
            description = "REST API to create new Theme"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "HTTP Status CREATED"
            ),
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed"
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

    @PostMapping("/create")
    ResponseEntity<ComplisutraApiResponse> createNUpdateTheme(@Valid @RequestBody ThemeDto themeDto) throws ComplisutraException;


//    @Operation(
//            summary = "Update Theme REST API",
//            description = "REST API to create new Theme"
//    )
//    @ApiResponses({
//            @ApiResponse(
//                    responseCode = "201",
//                    description = "HTTP Status CREATED"
//            ),
//            @ApiResponse(
//                    responseCode = "200",
//                    description = "HTTP Status OK"
//            ),
//            @ApiResponse(
//                    responseCode = "417",
//                    description = "Expectation Failed"
//            ),
//            @ApiResponse(
//                    responseCode = "500",
//                    description = "HTTP Status Internal Server Error",
//                    content = @Content(
//                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
//                    )
//            )
//    }
//    )
//
//    @PostMapping("/update")
//    ResponseEntity<ComplisutraApiResponse> updateTheme(@Valid @RequestBody ThemeDto themeDto) throws ComplisutraException;


    @Operation(
            summary = "Fetch Theme Details REST API",
            description = "REST API to fetch Theme details based on a theme id"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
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
    @GetMapping("/fetchByID")
    ResponseEntity<ComplisutraApiResponse> fetchThemeDetails(@RequestParam int themeID) throws ComplisutraException;


    @Operation(
            summary = "Fetch All Theme Details REST API",
            description = "REST API to fetch product details based on a request paramaters"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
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
    @GetMapping("/fetch")
    ResponseEntity<ComplisutraApiResponse> fetchThemes(@RequestParam(required = false) String themeName) throws ComplisutraException;


    @Operation(
            summary = "InActive Theme REST API",
            description = "REST API to inactive Theme based on an ThemeID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed"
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

    @DeleteMapping("/inActive")
    ResponseEntity<ComplisutraApiResponse> inActiveTheme(@RequestParam int themeID) throws ComplisutraException;


}
