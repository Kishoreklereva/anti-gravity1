package com.complisutra.assessment.selfcertification.rest;

import com.complisutra.assessment.selfcertification.app.services.model.requestDto.SelfCertificationMatrixReqDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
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
        name="CRUD REST APIs for Self Certification in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Self Certification details"
)
@RequestMapping(path="${complisutra.api.url}/v1/selfCertification", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface ISelfCertificationRest {
    @Operation(
            summary = "Create Process REST API",
            description = "REST API to initiate the self certification"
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
    public ResponseEntity<ComplisutraApiResponse> createSelfCertificationMatrix(@Valid @RequestBody SelfCertificationMatrixReqDto selfCertificationMatrixReqDto) throws ComplisutraException;

    @Operation(
            summary = "Update Self Certification REST API",
            description = "REST API to update Self Certification"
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
    public ResponseEntity<ComplisutraApiResponse> updateSelfCertificationMatrix(@Valid @RequestBody SelfCertificationMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException;


    @Operation(
            summary = "Fetch Self Certification Details REST API",
            description = "REST API to fetch Self Certification based on a selfCertificationMatrixID"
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
    @GetMapping("/fetchSelfCertificationByID")
    public ResponseEntity<ComplisutraApiResponse> fetchSelfCertificationByID(@RequestParam int selfCertificationMatrixID)  throws ComplisutraException;


    @Operation(
            summary = "Fetch All Self Certification Details REST API",
            description = "REST API to fetch All Self Certification "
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
    public ResponseEntity<ComplisutraApiResponse> fetchAllSelfCertification(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize ,
                                                               @RequestParam(required = false) String status,@RequestParam(required = false) String scaSerialNo,
                                                               @RequestParam(required = false)  Integer  organisationID,@RequestParam(required = false)Integer departmentID,
                                                               @RequestParam(required = false)String startDate, @RequestParam(required = false)String endDate)  throws ComplisutraException;



    @Operation(
            summary = "in-active self certification REST API",
            description = "REST API to inactive self certification based on an selfCertificationMatrixID"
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

    @DeleteMapping("/in-active")
    public ResponseEntity<ComplisutraApiResponse> inActiveSelfCertification(@RequestParam int selfCertificationMatrixID)  throws ComplisutraException;


}
