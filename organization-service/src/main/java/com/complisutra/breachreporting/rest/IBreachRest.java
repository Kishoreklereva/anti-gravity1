package com.complisutra.breachreporting.rest;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.breachreporting.app.service.model.ActionDto;
import com.complisutra.breachreporting.app.service.model.BreachRequestDto;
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
        name = "CRUD REST APIs for breach in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE breach details"
)
@RequestMapping(path = "${complisutra.api.url}/v1/breach", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IBreachRest {
    @Operation(
            summary = "Create Breach REST API",
            description = "REST API to create new Breach"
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
    public ResponseEntity<ComplisutraApiResponse> createBreach(@Valid @RequestBody BreachRequestDto breachRequestDto) throws ComplisutraException;

    @Operation(
            summary = "Create Breach REST API",
            description = "REST API to create new Breach"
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
    public ResponseEntity<ComplisutraApiResponse> updateBreach(@Valid @RequestBody BreachRequestDto breachRequestDto) throws ComplisutraException;

    @GetMapping("/fetchByID")
    public ResponseEntity<ComplisutraApiResponse> fetchBreachById(@RequestParam Integer breachID) throws ComplisutraException;

    @GetMapping("/fetchAllBreach")
    public ResponseEntity<ComplisutraApiResponse> fetchAll(@RequestParam Integer pageNo,@RequestParam Integer pageSize,@RequestParam (required = false) String status,@RequestParam (required = false) String issueNumber, @RequestParam (required = false) Integer organisationID,@RequestParam (required = false) String orgType) throws ComplisutraException;

    @DeleteMapping("/inActive")
    public ResponseEntity<ComplisutraApiResponse> inActiveBreach(@RequestParam Integer breachID)  throws ComplisutraException;

    @PostMapping("/createAction")
    public ResponseEntity<ComplisutraApiResponse> createAction(@RequestBody ActionDto actionDto) throws ComplisutraException;
    @PutMapping("/updateAction")
    public ResponseEntity<ComplisutraApiResponse> updateAction(@RequestBody ActionDto actionDto) throws ComplisutraException;

    @GetMapping("/fetchActionByBreachID")
    public ResponseEntity<ComplisutraApiResponse> fetchActionById(@RequestParam Integer breachID) throws ComplisutraException;

    @DeleteMapping("/inActiveAction")
    public ResponseEntity<ComplisutraApiResponse> inActiveAction(@RequestParam Integer actionID)  throws ComplisutraException;

}
