package com.complisutra.circular.rest;

import com.complisutra.circular.app.service.model.CircularDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.process.app.services.model.requestDto.ProcessDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "CRUD REST APIs for Circular in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Circular details"
)
@RequestMapping(path = "${complisutra.api.url}/v1/circular", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface ICircularRest {

    @Operation(
            summary = "Create Circular REST API",
            description = "REST API to create new Circular"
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
    public ResponseEntity<ComplisutraApiResponse> createCircular(@Valid @RequestBody CircularDto circularDto) throws ComplisutraException;

    @Operation(
            summary = "updateCircular",
            description = "REST API to Update Circular details based on Given Input"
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
    @PutMapping("/updateCircular")
    public ResponseEntity<ComplisutraApiResponse> updateCircular(@Valid @RequestBody CircularDto circularDto) throws ComplisutraException;


    @Operation(
            summary = "Fetch Circular Details REST API",
            description = "REST API to fetch Circular details based on a Circular id"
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
    public ResponseEntity<ComplisutraApiResponse> fetchCircularByID(@RequestParam Integer CircularID) throws ComplisutraException;


    @Operation(
            summary = "Fetch All Circular Details REST API",
            description = "REST API to fetch Circular details based on a request paramaters"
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
    @GetMapping("/fetchAllCircular")
    public ResponseEntity<ComplisutraApiResponse> fetchAllCircular(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize ,@RequestParam(required = false) String status,@RequestParam(required = false) String circularSerialNo,@RequestParam(required = false) String circularName,@RequestParam(required = false) String productName,@RequestParam(required = false) String organisationName,@RequestParam(required = false) Integer organisationID) throws ComplisutraException;

    @Operation(
            summary = "Fetch All Validator Circular Details REST API",
            description = "REST API to fetch Circular details based on a request paramaters"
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
    @GetMapping("/fetchAllValidatorCircular")
    public ResponseEntity<ComplisutraApiResponse> fetchAllValidatorCircular(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize ,@RequestParam(required = false) String status,@RequestParam(required = false) String circularSerialNo,@RequestParam(required = false) String circularName,@RequestParam(required = false) String productName,@RequestParam(required = false) String organisationName,@RequestParam (required = false)Integer organisationID) throws ComplisutraException;

    @Operation(
            summary = " Validate Circular",
            description = "REST API to Validate Circular details based on Given Input"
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
    @PutMapping("/validateCircular")
    public ResponseEntity<ComplisutraApiResponse> validateCircular(@RequestBody CircularDto circularDto) throws ComplisutraException;

    @Operation(
            summary = "InActive Circular REST API",
            description = "REST API to inactive Circular based on an CircularID"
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
    public ResponseEntity<ComplisutraApiResponse> inActiveCircular(@RequestParam Integer circularID) throws ComplisutraException;


    @Operation(
            summary = "Change management Circular",
            description = "REST API to modify Circular details based on Given Input"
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
    @PutMapping(value = "/modifyCircular")
    public ResponseEntity<ComplisutraApiResponse> modifyCircular(@RequestBody CircularDto circularDto) throws ComplisutraException;


    @Operation(
            summary = "circular summary REST API",
            description = "REST API to create new version of circular"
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
    @GetMapping("/circularSummary")
    public ResponseEntity<ComplisutraApiResponse> getCircularSummary(@RequestParam Integer circularID) throws ComplisutraException;

    @GetMapping("/fetchAllCircularByGroupCircular")
    public ResponseEntity<ComplisutraApiResponse> fetchCircular(@RequestParam  Integer groupCircularID)  throws ComplisutraException;

    @DeleteMapping("/inActiveRegulation")
    public ResponseEntity<ComplisutraApiResponse> inActiveRegulation(@RequestParam(required = false) int regulationID)  throws ComplisutraException;
}
