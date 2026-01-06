package com.complisutra.control.rest;

import com.azure.core.annotation.Put;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.control.app.domain.entity.Control;
import com.complisutra.control.app.service.model.ControlDto;
import com.complisutra.groupcircular.app.service.model.GroupCircularDto;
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
        name = "CRUD REST APIs for  Control in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE  Control details"
)
@RequestMapping(path = "${complisutra.api.url}/v1/risk_and_control/control", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IControlRest {
    @Operation(
            summary = "Create Control REST API",
            description = "REST API to create new Control"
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
    public ResponseEntity<ComplisutraApiResponse> createControl(@Valid @RequestBody ControlDto controlDto) throws ComplisutraException;


    @Operation(
            summary = "Update Control REST API",
            description = "REST API to update new Control"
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

    @PutMapping("/update")
    public ResponseEntity<ComplisutraApiResponse> updateControl(@Valid @RequestBody ControlDto controlDto) throws ComplisutraException;

    @Operation(
            summary = "Fetch Controls Details REST API",
            description = "REST API to fetch control details based on a control id"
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
    public ResponseEntity<ComplisutraApiResponse> fetchControlDetails(@RequestParam
                                                                           int controlID)  throws ComplisutraException;

    @Operation(
            summary = "Fetch All control Details REST API",
            description = "REST API to fetch control details based on a request paramaters"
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
    public ResponseEntity<ComplisutraApiResponse> fetchControls(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize,@RequestParam (required = false)String controlDescription)  throws ComplisutraException;

    @Operation(
            summary = "InActive control REST API",
            description = "REST API to inactive control based on an controlID"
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
    public ResponseEntity<ComplisutraApiResponse> inActiveControl(@RequestParam int controlID)  throws ComplisutraException;

    @GetMapping("/getRiskControlDescription")
    public ResponseEntity<ComplisutraApiResponse> getRiskControlDescription(@RequestParam Integer referenceID,@RequestParam String referenceType) throws ComplisutraException;


    @Operation(
            summary = "Risk Control Mapping REST API",
            description = "REST API to map Risk Control Mapping"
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
    @GetMapping("/risk-control-mapping")
    public ResponseEntity<ComplisutraApiResponse> riskControlMapping(@RequestParam(required = true) Integer riskMappingID, @RequestParam(required = true) Integer controlID)  throws ComplisutraException;

    @GetMapping("/fetchControls")
    public ResponseEntity<ComplisutraApiResponse> fetchControls(@RequestParam  Integer referenceID,@RequestParam String referenceType)  throws ComplisutraException;


    @DeleteMapping("/inActiveRiskControlMapping")
    public ResponseEntity<ComplisutraApiResponse> inActiveRiskControlMapping(@RequestParam Integer riskMappingID,@RequestParam Integer controlID)  throws ComplisutraException;

    @GetMapping("/fetchControlByRiskID")
    public ResponseEntity<ComplisutraApiResponse> fetchControlByRiskID(@RequestParam Integer riskID)  throws ComplisutraException;



}
