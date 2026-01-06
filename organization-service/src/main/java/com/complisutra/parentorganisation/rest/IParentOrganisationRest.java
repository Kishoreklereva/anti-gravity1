package com.complisutra.parentorganisation.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.parentorganisation.app.services.model.ParentOrganisationDto;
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
        name = "CRUD REST APIs for Parent Organisation in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Parent Organisation details"
)
@RequestMapping(path="${complisutra.api.url}/v1/parent-organisation", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IParentOrganisationRest {

    @Operation(
            summary = "Create Organisation REST API",
            description = "REST API to create new organisation"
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
    public ResponseEntity<ComplisutraApiResponse> createParentOrganization(@Valid @RequestBody ParentOrganisationDto parentOrganisationDto) throws ComplisutraException;


    @Operation(
            summary = "Create Organisation REST API",
            description = "REST API to create new organisation"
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
    @PostMapping("/update")
    public ResponseEntity<ComplisutraApiResponse> updateParentOrganization(@Valid @RequestBody ParentOrganisationDto parentOrganisationDto) throws ComplisutraException;

    @Operation(
            summary = "Fetch Organisation Details REST API",
            description = "REST API to fetch organisation details based on a organisation id"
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
    public ResponseEntity<ComplisutraApiResponse> fetchOrganizationDetails(@RequestParam
                                                               int organizationID)  throws ComplisutraException;

    @Operation(
            summary = "Fetch All Organisation Details REST API",
            description = "REST API to fetch organisation details based on a request paramaters"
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
    public ResponseEntity<ComplisutraApiResponse> fetchOrganizations(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize,@RequestParam(required = false) String organizationName)  throws ComplisutraException;

    @Operation(
            summary = "InAvtive Organisation REST API",
            description = "REST API to inactive organisation based on an organizationID"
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
    public ResponseEntity<ComplisutraApiResponse> inActiveOrganization(@RequestParam
                                                                int organizationID)  throws ComplisutraException;


}
