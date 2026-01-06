package com.complisutra.krikci.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.krikci.app.service.model.KriDto;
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
        name = "CRUD REST APIs for kri in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE kri details"
)
@RequestMapping(path = "${complisutra.api.url}/v1/kri", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IKriRest {

    @Operation(
            summary = "Create Kri REST API",
            description = "REST API to create new Kri"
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
    public ResponseEntity<ComplisutraApiResponse> createKri(@Valid @RequestBody KriDto kriDto) throws ComplisutraException;

    @PutMapping("/update")
    public ResponseEntity<ComplisutraApiResponse> updateIssue(@Valid @RequestBody KriDto kriDto)throws ComplisutraException;

    @GetMapping("/fetchByRiskID")
    public ResponseEntity<ComplisutraApiResponse> fetchRiskDetails(@RequestParam Integer riskID)  throws ComplisutraException;

    @GetMapping("/fetchByID")
    public ResponseEntity<ComplisutraApiResponse> fetchKriById(@RequestParam Integer kriID) throws ComplisutraException;

    @GetMapping("/calculateInterpretation")
    public ResponseEntity<ComplisutraApiResponse> calculateInterpretation(@RequestParam Integer kriValue,@RequestParam String kriValueIndicator) throws ComplisutraException;

    @GetMapping("/fetchAll")
    public ResponseEntity<ComplisutraApiResponse> fetchAllSelfCertification(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize ,
                                                                            @RequestParam(required = false) String status,@RequestParam(required = false) String kriSerialNo,
                                                                            @RequestParam(required = false)  Integer  organisationID,@RequestParam(required = false)Integer departmentID)  throws ComplisutraException;


    @DeleteMapping("/inActiveKri")
    public ResponseEntity<ComplisutraApiResponse> inActiveKri(@RequestParam Integer kriID)  throws ComplisutraException;

}
