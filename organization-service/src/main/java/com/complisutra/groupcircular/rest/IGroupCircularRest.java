package com.complisutra.groupcircular.rest;

import com.complisutra.groupcircular.app.service.model.GroupCircularDto;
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
        name = "CRUD REST APIs for Group Circular in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Group Circular details"
)
@RequestMapping(path = "${complisutra.api.url}/v1/group-circular", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IGroupCircularRest {

    @Operation(
            summary = "Create Group Circular REST API",
            description = "REST API to create new Group Circular"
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
    public ResponseEntity<ComplisutraApiResponse> createGroupCircular(@Valid @RequestBody GroupCircularDto groupCircularDto) throws ComplisutraException;


    @Operation(
            summary = "Update Group Circular REST API",
            description = "REST API to create new Group Circular"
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

    @PostMapping("/update")
    public ResponseEntity<ComplisutraApiResponse> updateGroupCircular(@Valid @RequestBody GroupCircularDto groupCircularDto) throws ComplisutraException;



    @Operation(
            summary = "Fetch GroupCircular Details REST API",
            description = "REST API to fetch GroupCircular details based on a GroupCircular id"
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
    public ResponseEntity<ComplisutraApiResponse> fetchGroupCircularDetails(@RequestParam int groupCircularID) throws ComplisutraException;


    @Operation(
            summary = "Fetch All GroupCircular Details REST API",
            description = "REST API to fetch GroupCircular details based on a request paramaters"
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
    public ResponseEntity<ComplisutraApiResponse> fetchGroupCircular(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize,@RequestParam(required = false) String groupCircularName,@RequestParam(required = false) Integer organisationID) throws ComplisutraException;


    @Operation(
            summary = "InActive Group Circular REST API",
            description = "REST API to inactive Group Circular based on an groupCircularID"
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
    public ResponseEntity<ComplisutraApiResponse> inActiveGroupCircular(@RequestParam int groupCircularID) throws ComplisutraException;

}
