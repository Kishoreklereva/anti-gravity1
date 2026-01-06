package com.complisutra.process.rest;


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
import jakarta.persistence.Column;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(
            name="CRUD REST APIs for Process in Complisutra",
            description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Process details"
    )
    @RequestMapping(path="${complisutra.api.url}/v1/process", produces = {MediaType.APPLICATION_JSON_VALUE})
    @Validated
    public interface IProcessRest {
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

    @PostMapping(value = "/process-creator/create")
    public ResponseEntity<ComplisutraApiResponse> createProcess(@RequestBody ProcessDto processDto) throws ComplisutraException;

    @Operation(
            summary = "Update Process REST API",
            description = "REST API to update new Process"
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
    @PutMapping("/process-creator/update")
    public ResponseEntity<ComplisutraApiResponse> updateProcess(@Valid @RequestBody ProcessDto processDto) throws ComplisutraException;

    @Operation(
            summary = "Fetch Process SubProcess Details REST API",
            description = "REST API to fetch Process details based on a Process id"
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

    //validator
    @GetMapping("/process-creator/fetchByID")
    public ResponseEntity<ComplisutraApiResponse> fetchProcessDetailsByID(@RequestParam
                                                                           int processID)  throws ComplisutraException;

    @Operation(
            summary = "Fetch All Process Details REST API",
            description = "REST API to fetch Process details based on a request paramaters"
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
    @GetMapping("/process-creator/fetchAll")
    public ResponseEntity<ComplisutraApiResponse> fetchAllProcess(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize ,@RequestParam(required = false) String status,@RequestParam(required = false) String processSerialNo,@RequestParam(required = false) String processName,@RequestParam(required = false) String productName,@RequestParam(required = false) String organisationName,@RequestParam (required = false)  Integer organisationID)  throws ComplisutraException;

    @Operation(
            summary = "InAvtive Process REST API",
            description = "REST API to inactive process based on an processID"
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
    public ResponseEntity<ComplisutraApiResponse> inActiveProcess(@RequestParam
                                                                       int processID)  throws ComplisutraException;
    @GetMapping("process-validator/fetch")
    public ResponseEntity<ComplisutraApiResponse> fetchValidatorProcess(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize ,@RequestParam(required = false) String status,@RequestParam(required = false) String processSerialNo,@RequestParam(required = false) String processName,@RequestParam(required = false) String productName,@RequestParam(required = false) String organisationName,@RequestParam (required = false) Integer organisationID)  throws ComplisutraException;

    @PutMapping(value = "/process-validator/validate")
    public ResponseEntity<ComplisutraApiResponse> createValidatorProcess(@RequestBody ProcessDto processDto) throws ComplisutraException;

    @PutMapping(value = "/process-creator/modify")
    public ResponseEntity<ComplisutraApiResponse> modifyProcess(@RequestBody ProcessDto processDto) throws ComplisutraException;

    @Operation(
            summary = "Get level  REST API",
            description = "REST API to get level details based on a request paramaters"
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
    @GetMapping("/process-creator/getConfigurableMaster")
    public ResponseEntity<ComplisutraApiResponse> getConfigurableMaster(@RequestParam int parentID,@RequestParam(required = false) String key,@RequestParam(required = false)  int organisationID)  throws ComplisutraException;

    @GetMapping("/process-creator/statusCount")
    public ResponseEntity<ComplisutraApiResponse> getStatusCount()  throws ComplisutraException;

    @GetMapping("/process-validator/fetchByID")
    public ResponseEntity<ComplisutraApiResponse> fetchProcessDetailByID(@RequestParam int processID)  throws ComplisutraException;

    @GetMapping("/process-validator/statusCount")
    public ResponseEntity<ComplisutraApiResponse> getValidatorStatusCount()  throws ComplisutraException;

    @GetMapping("/process-validator/getConfigurableMaster")
    public ResponseEntity<ComplisutraApiResponse> getValidatorConfigurableMaster(@RequestParam int parentID,@RequestParam(required = false) String key,@RequestParam(required = false)  int organisationID)  throws ComplisutraException;

    @GetMapping("/process-creator/getSubProcess")
    public ResponseEntity<ComplisutraApiResponse> getSubProcess(@RequestParam Integer processID)  throws ComplisutraException;

    @GetMapping("/process-creator/getProcessList")
    public ResponseEntity<ComplisutraApiResponse> getProcesses(@RequestParam Integer processID)  throws ComplisutraException;

    @GetMapping("/summary")
    public ResponseEntity<ComplisutraApiResponse> getSummary(@RequestParam Integer processID) throws ComplisutraException;

    @GetMapping("/process-creator/fetchCircular")
    public ResponseEntity<ComplisutraApiResponse> fetchCircular(@RequestParam(required = false) Integer departmentID) throws ComplisutraException;


    @DeleteMapping("/inActiveSubProcess")
    public ResponseEntity<ComplisutraApiResponse> inActivesubProcess(@RequestParam(required = false) int subProcessID)  throws ComplisutraException;
}
