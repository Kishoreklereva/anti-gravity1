package com.complisutra.assessment.scenario.rest;

import com.complisutra.assessment.scenario.app.service.model.requestDto.ScenarioDto;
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
        name="CRUD REST APIs for Scenario Assessment in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Scenario details"
)
@RequestMapping(path="${complisutra.api.url}/v1/scenario", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IScenarioAssessment {
    @Operation(
            summary = "Create Scenario REST API",
            description = "REST API to initiate the Scenario"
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
    public ResponseEntity<ComplisutraApiResponse> createScenario(@Valid @RequestBody ScenarioDto scenarioDto) throws ComplisutraException;

    @Operation(
            summary = "Update Scenario REST API",
            description = "REST API to update Scenario"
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
    public ResponseEntity<ComplisutraApiResponse> updateScenario(@Valid @RequestBody ScenarioDto scenarioDto) throws ComplisutraException;

    @GetMapping("/fetchScenarioByID")
    public ResponseEntity<ComplisutraApiResponse> fetchScenarioByID(@RequestParam int scenarioID)  throws ComplisutraException;


    @Operation(
            summary = "Fetch All Scenario Details REST API",
            description = "REST API to fetch All Scenario "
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
    public ResponseEntity<ComplisutraApiResponse> fetchAllScenario(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize ,
                                                                            @RequestParam(required = false) String status,@RequestParam(required = false) String scenarioSerialNo,
                                                                            @RequestParam(required = false)  Integer  organisationID)throws ComplisutraException;



    @Operation(
            summary = "in-active scenario REST API",
            description = "REST API to inactive scenario based on an scenarioID"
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
    public ResponseEntity<ComplisutraApiResponse> inActiveScenario(@RequestParam int scenarioID)  throws ComplisutraException;

    @GetMapping("/regressionModelResult")
    public ResponseEntity<ComplisutraApiResponse> regressionModelResult(@RequestParam (required = true)Integer scenarioID)  throws ComplisutraException;

    @GetMapping("/nonStatisticalAnalysisResult")
    public ResponseEntity<ComplisutraApiResponse> nonStatisticalResult(@RequestParam (required = true)Integer scenarioID)  throws ComplisutraException;

}
