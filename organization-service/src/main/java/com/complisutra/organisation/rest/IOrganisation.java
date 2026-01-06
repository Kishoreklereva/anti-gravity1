package com.complisutra.organisation.rest;


import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.organisation.app.services.model.OrganisationDto;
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
        name = "CRUD REST APIs for Organisation  in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Organisation  details"
)
@RequestMapping(path="${complisutra.api.url}/v1/organisation", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IOrganisation {
    @Operation(
            summary = "Create Organisation Rest  Api",
            description ="REST API to create new organization"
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
    })

    @PostMapping("/create")
    public ResponseEntity<ComplisutraApiResponse> createOrganization(@Valid @RequestBody OrganisationDto organisationDto) throws ComplisutraException;


    @Operation(
            summary = "Update Organisation Rest  Api",
            description ="REST API to update new organization"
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
    })

    @PostMapping("/update")
    public ResponseEntity<ComplisutraApiResponse> updateOrganization(@Valid @RequestBody OrganisationDto organisationDto) throws ComplisutraException;


    @Operation(
            summary = "Fetch Organisation REST API",
            description = "REST API to fetch  Organisation  details based on a request paramaters"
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
    public ResponseEntity<ComplisutraApiResponse> fetchOrganizationUnitType(@RequestParam(required = false) String organizationType,
                                                                            @RequestParam(required = false) String organisationName,
                                                                            @RequestParam(required = false) String departmentName,@RequestParam(required = false) Integer userID,
                                                                            @RequestParam(required = false) Integer parentOrganisationID)  throws ComplisutraException;



    @Operation(
            summary = "Fetch All Organisation REST API",
            description = "REST API to fetch  Organisation  details based on a request paramaters"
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
    @GetMapping("/fetchAll")
    public ResponseEntity<ComplisutraApiResponse> fetchAllOrganizationUnit()  throws ComplisutraException;

    @Operation(
            summary = "InAvtive Organisations REST API",
            description = "REST API to inactive organisation based on an organisationID"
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
    public ResponseEntity<ComplisutraApiResponse> inActiveOrganizationUnit(@RequestParam int organisationID)  throws ComplisutraException;

    @GetMapping ("/fetchCodeAndRegion")
    public ResponseEntity<ComplisutraApiResponse> fetchCodeAndRegion(@RequestParam  int organizationID)  throws ComplisutraException;

    @GetMapping ("/fetchEnterpriseRisk")
    public ResponseEntity<ComplisutraApiResponse> fetchEnterpriseRisk(@RequestParam(required = false) Integer revenue,@RequestParam(required = false) Integer expenditure,@RequestParam(required = false) Integer marketShare,
                                                                      @RequestParam(required = false) Integer technology,@RequestParam(required = false) Integer peopleAndProcess,@RequestParam(required = false) Integer legalAndRegulatory,
                                                                      @RequestParam(required = false) Integer externalComplications,@RequestParam(required = false) Integer marketAndReputation,
                                                                      @RequestParam  int estimateOfChanceOnEnterpriseImpact)  throws ComplisutraException;
}
