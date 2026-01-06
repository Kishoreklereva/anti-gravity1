package com.complisutra.risk.rest;


import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.risk.app.service.model.RiskDto;
import com.complisutra.risk.app.service.model.RiskMappingDto;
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
        name="CRUD REST APIs for Risk in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Risk details"
)
@RequestMapping(path="${complisutra.api.url}/v1/risk", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IRiskRest {

    @Operation(
            summary = "Create Risk REST API",
            description = "REST API to create new Risk"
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
    public ResponseEntity<ComplisutraApiResponse> createRisk(@Valid @RequestBody RiskDto riskDto) throws ComplisutraException;

    @Operation(
            summary = "Update Risk REST API",
            description = "REST API to update new Risk"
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
    public ResponseEntity<ComplisutraApiResponse> updateRisk(@Valid @RequestBody RiskDto riskDto) throws ComplisutraException;



    @Operation(
            summary = "Fetch risk Details REST API",
            description = "REST API to fetch risk details based on a riskID"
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
    public ResponseEntity<ComplisutraApiResponse> fetchRiskDetails(@RequestParam Integer riskID)  throws ComplisutraException;


    @Operation(
            summary = "Fetch All Risk Details REST API",
            description = "REST API to fetch Risk details based on a request paramaters"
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
    public ResponseEntity<ComplisutraApiResponse> fetchRisk(@RequestParam(required = false) String riskDescription,@RequestParam(required = false) String riskNumber,
                                                            @RequestParam (required = false) String referenceType,@RequestParam(required = false)  Integer referenceID)  throws ComplisutraException;

    @Operation(
            summary = "InActive Risk REST API",
            description = "REST API to inactive Risk based on an RiskID"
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

    @DeleteMapping("/inActiveRisk")
    public ResponseEntity<ComplisutraApiResponse> inActiveRisk(@RequestParam int riskID)  throws ComplisutraException;

    @Operation(
            summary = "Create Risk Mapping REST API",
            description = "REST API to create new Risk"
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

    @PostMapping("/createRiskMapping")
    public ResponseEntity<ComplisutraApiResponse> createRiskMapping(@Valid @RequestBody RiskMappingDto riskMappingDto) throws ComplisutraException;

    @GetMapping("/fetchAll")
    public ResponseEntity<ComplisutraApiResponse> fetchRisk(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize,@RequestParam(required = false) String riskDescription,
                                                            @RequestParam(required = false) String riskNumber,@RequestParam(required = false) String riskCategory,@RequestParam(required = false) String riskSubCategory,@RequestParam(required = false) Integer processID,@RequestParam(required = false) Integer circularID,
                                                            @RequestParam(required = false) Integer subProcessID,@RequestParam(required = false) Integer regulationID)  throws ComplisutraException;


    @DeleteMapping("/inActiveRiskMapping")
    public ResponseEntity<ComplisutraApiResponse> inActiveRiskMapping(@RequestParam Integer riskID,@RequestParam String referenceType,@RequestParam Integer referenceID,@RequestParam(required = false) Integer childReferenceID)  throws ComplisutraException;


    @Operation(
            summary = "Find Risk for process and circular id REST API",
            description = "REST API to Find Risk for process and circular id "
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

    @GetMapping("/fetchProcessCircularRisk")
    public ResponseEntity<ComplisutraApiResponse> fetchProcessCircularRisk(@RequestParam Integer riskID,@RequestParam String referenceType,@RequestParam Integer referenceID)  throws ComplisutraException;

//    @Operation(
//            summary = "Find Risk for process id REST API",
//            description = "REST API to Find Risk for process id "
//    )
//    @ApiResponses({
//            @ApiResponse(
//                    responseCode = "201",
//                    description = "HTTP Status CREATED"
//            ),
//            @ApiResponse(
//                    responseCode = "200",
//                    description = "HTTP Status OK"
//            ),
//            @ApiResponse(
//                    responseCode = "417",
//                    description = "Expectation Failed"
//            ),
//            @ApiResponse(
//                    responseCode = "500",
//                    description = "HTTP Status Internal Server Error",
//                    content = @Content(
//                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
//                    )
//            )
//    }
//    )
//
//    @GetMapping("/fetchCircularRisk")
//    public ResponseEntity<ComplisutraApiResponse> fetchCircularRisk(@RequestParam Integer riskID,@RequestParam Integer circularID)  throws ComplisutraException;


    @Operation(
            summary = "Find Risk By Id REST API",
            description = "REST API to Find Risk By Id  and associated process and circular"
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

    @GetMapping("/fetchProcessAndCircularByRiskID")
    public ResponseEntity<ComplisutraApiResponse> fetchProcessAndCircularByRiskID(@RequestParam Integer riskID,@RequestParam(required = false) Integer processID,
                                                                                  @RequestParam(required = false) Integer subProcessID,@RequestParam(required = false) Integer circularID,
                                                                                  @RequestParam(required = false) Integer regulationID, @RequestParam(required = true) Integer organisationID, @RequestParam(required = true) String riskCategory)  throws ComplisutraException;

    @GetMapping("/fetchAllIssueRisk")
    public ResponseEntity<ComplisutraApiResponse> fetchAllIssueRisk(@RequestParam Integer riskID,@RequestParam  String referenceType)  throws ComplisutraException;
    
    @GetMapping("/fetchRiskMappingId")
    public ResponseEntity<ComplisutraApiResponse> fetchRiskMapingId(@RequestParam Integer riskID,@RequestParam  Integer regulationId)  throws ComplisutraException;
    

}
