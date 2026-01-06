package com.complisutra.assessment.compliancerisk.rest;

import com.complisutra.assessment.compliancerisk.app.services.model.requestDto.ComplianceRiskControlMatrixReqDto;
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
        name="CRUD REST APIs for Compliance RiskControlAssessment in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE ComplianceRiskControlAssessment details"
)
@RequestMapping(path="${complisutra.api.url}/v1/complianceRiskControlAssessment", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IComplianceRiskRest {
    @Operation(
            summary = "Create Process REST API",
            description = "REST API to create new Process"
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
    public ResponseEntity<ComplisutraApiResponse> createComplianceRiskControlMatrix(@Valid @RequestBody ComplianceRiskControlMatrixReqDto complianceRiskControlMatrixReqDto) throws ComplisutraException;


    @PutMapping("/update")
    public ResponseEntity<ComplisutraApiResponse> updateRiskControlMatrix(@Valid @RequestBody ComplianceRiskControlMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException;

    @GetMapping("/fetchGroupCircular")
    public ResponseEntity<ComplisutraApiResponse> fetchRisk(@RequestParam Integer themeID, @RequestParam Integer organisationID)  throws ComplisutraException;


    @GetMapping("/fetchCRAById")
    public ResponseEntity<ComplisutraApiResponse> fetchCRAById(@RequestParam int complianceRiskControlMatrixID)  throws ComplisutraException;

    @GetMapping("/fetchAll")
    public ResponseEntity<ComplisutraApiResponse> fetchAllCRA(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize ,
                                                               @RequestParam(required = false) String status,@RequestParam(required = false) String rcsaSerialNo,
                                                               @RequestParam(required = false)  Integer  organisationID,@RequestParam(required = false)Integer departmentID,
                                                               @RequestParam(required = false)String startDate, @RequestParam(required = false)String endDate)  throws ComplisutraException;


    @GetMapping("/fetchRiskByID")
    public ResponseEntity<ComplisutraApiResponse> fetchByID(@RequestParam (required = false) Integer organisationID,@RequestParam(required = false) Integer departmentID,@RequestParam(required = false) Integer themeID,@RequestParam(required = false) Integer groupCircularID,@RequestParam(required = false) Integer circularID) throws ComplisutraException;

    @GetMapping("/PerformCRA")
    public ResponseEntity<ComplisutraApiResponse> performRCSA(@RequestParam (required = true)Integer complianceRiskControlMatrixID)  throws ComplisutraException;

    @GetMapping("/getCRAResult")
    public ResponseEntity<ComplisutraApiResponse> getCRAResult(@RequestParam (required = true)Integer complianceRiskControlMatrixID)  throws ComplisutraException;

    @DeleteMapping("/inActive")
    public ResponseEntity<ComplisutraApiResponse> inActive(@RequestParam Integer complianceRiskControlMatrixID)  throws ComplisutraException;

}
