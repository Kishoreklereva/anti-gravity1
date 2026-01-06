package com.complisutra.incident.rest;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.incident.app.service.model.IncidentDto;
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
        name = "CRUD REST APIs for Incident in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Incident details"
)
@RequestMapping(path = "${complisutra.api.url}/v1/incident", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IIncidentRest {
    @Operation(
            summary = "Create Incident REST API",
            description = "REST API to create new Incident"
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
    public ResponseEntity<ComplisutraApiResponse> createIncident(@Valid @RequestBody IncidentDto incidentDto) throws ComplisutraException;

    @Operation(
            summary = "update incident",
            description = "REST API to Update Incident details based on Given Input"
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
    @PutMapping("/update")
    public ResponseEntity<ComplisutraApiResponse> updateIncident(@Valid @RequestBody IncidentDto incidentDto) throws ComplisutraException;

    @GetMapping("/fetchByID")
    public ResponseEntity<ComplisutraApiResponse> fetchIncidentById(@RequestParam Integer incidentID) throws ComplisutraException;

    @GetMapping("/fetchAllIncident")
    public ResponseEntity<ComplisutraApiResponse> fetchAll(@RequestParam Integer pageNo,@RequestParam Integer pageSize,@RequestParam (required = false) String status,@RequestParam (required = false) String incidentSerialNo,
                                                           @RequestParam (required = false) Integer organisationID, @RequestParam (required = false)Integer departmentID, @RequestParam (required = false)Integer branchID) throws ComplisutraException;

    @Operation(
            summary = "InActive Incident REST API",
            description = "REST API to inactive Incident based on and IncidentID"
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
    public ResponseEntity<ComplisutraApiResponse> inActiveIncident(@RequestParam Integer incidentID)  throws ComplisutraException;


}
