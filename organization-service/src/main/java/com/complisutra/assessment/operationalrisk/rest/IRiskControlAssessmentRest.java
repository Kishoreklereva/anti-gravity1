package com.complisutra.assessment.operationalrisk.rest;


import com.complisutra.assessment.operationalrisk.app.services.model.requestDto.RiskControlMatrixReqDto;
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
        name="CRUD REST APIs for RiskControlAssessment in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE RiskControlAssessment details"
)
@RequestMapping(path="${complisutra.api.url}/v1/riskControlAssessment", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IRiskControlAssessmentRest {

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
    public ResponseEntity<ComplisutraApiResponse> createRiskControlMatrix(@Valid @RequestBody RiskControlMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException;

    @PutMapping("/update")
    public ResponseEntity<ComplisutraApiResponse> updateRiskControlMatrix(@Valid @RequestBody RiskControlMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException;

    @GetMapping("/fetchByID")
    public ResponseEntity<ComplisutraApiResponse> fetchByID(@RequestParam (required = false) Integer organisationID,@RequestParam(required = false) Integer departmentID,@RequestParam(required = false) Integer productID,@RequestParam(required = false) Integer processID) throws ComplisutraException;

    @GetMapping("/processesByProduct")
    public ResponseEntity<ComplisutraApiResponse> getProcessesByProduct(@RequestParam Integer productID) throws ComplisutraException;

    @GetMapping("/getDepartmentByproduct")
    public ResponseEntity<ComplisutraApiResponse> getDepartmentByproduct(@RequestParam Integer departmentID) throws ComplisutraException;

    @GetMapping("/fetchByRSCAId")
    public ResponseEntity<ComplisutraApiResponse> fetchRCSAByID(@RequestParam int riskControlMatrixID)  throws ComplisutraException;

    @GetMapping("/fetchAll")
    public ResponseEntity<ComplisutraApiResponse> fetchAllRCSA(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize ,
                                                               @RequestParam(required = false) String status,@RequestParam(required = false) String rcsaSerialNo,
                                                               @RequestParam(required = false)  Integer  organisationID,@RequestParam(required = false)Integer departmentID,
                                                                @RequestParam(required = false)String startDate, @RequestParam(required = false)String endDate)  throws ComplisutraException;

    @GetMapping("/PerformRCSA")
    public ResponseEntity<ComplisutraApiResponse> performRCSA(@RequestParam (required = true)Integer riskControlMatrixID)  throws ComplisutraException;

    @GetMapping("/getRCSAResult")
    public ResponseEntity<ComplisutraApiResponse> getRCSAResult(@RequestParam (required = true)Integer riskControlMatrixID)  throws ComplisutraException;

    @DeleteMapping("/inActive")
    public ResponseEntity<ComplisutraApiResponse> inActive(@RequestParam Integer riskControlMatrixID)  throws ComplisutraException;

}