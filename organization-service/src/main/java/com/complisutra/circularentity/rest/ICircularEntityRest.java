package com.complisutra.circularentity.rest;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.complisutra.circularentity.app.services.model.CircularDetailsResponseDto;
import com.complisutra.circularentity.app.services.model.CircularTypeDto;
import com.complisutra.circularentity.app.services.model.CreateObligationsRequest;
import com.complisutra.circularentity.app.services.model.EntityCircularDto;
import com.complisutra.circularentity.app.services.model.EntityOptionDto;
import com.complisutra.circularentity.app.services.model.ObligationDto;
import com.complisutra.circularentity.app.services.model.YearDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;


@RequestMapping(path = "${complisutra.api.url}/v1/circularentity", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface ICircularEntityRest {
    @Operation(
            summary = "Create CircularEntity REST API",
            description = "REST API to creaate CircularEntity"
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
    })
    @PostMapping("/create")
    public ResponseEntity<ComplisutraApiResponse> createCircularEntity(@Valid @RequestBody CircularDetailsResponseDto circularDetailsResponseDto) throws ComplisutraException;
    
    @PostMapping(value ="/bulkEntityCreate",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<ComplisutraApiResponse> bulkEntityCreate(@Valid @RequestParam("file") MultipartFile file )throws ComplisutraException;
    
    
    @Operation(
            summary = "Create circularType REST API",
            description = "REST API to get CircularEntity list"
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
    })
    @PostMapping("/createCircularType")
    public ResponseEntity<ComplisutraApiResponse> createCircularType(@Valid @RequestBody CircularTypeDto circularTypeDto) throws ComplisutraException;
    
 
    @GetMapping("/fetchCircularType")
    public ResponseEntity<ComplisutraApiResponse> fetchCircularType(@RequestParam(value = "optionName", required = false) String entityName) throws ComplisutraException;
    
    @Operation(
            summary = "Create circularTypeMenus REST API",
            description = "REST API to get CircularEntity list"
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
    })
    @PostMapping("/createCircularTypeMenu")
    public ResponseEntity<ComplisutraApiResponse> createCircularTypeMenu(@Valid @RequestBody EntityOptionDto entityOptionDto) throws ComplisutraException;
    
    
    @GetMapping("/fetchMenus")
    public ResponseEntity<ComplisutraApiResponse> fetchMenus(@RequestParam("circularTypeId") Integer circularTypeId, 
            @RequestParam(value = "optionName", required = false) String optionName) throws ComplisutraException;
    
    @PostMapping("/createYear")
    public ResponseEntity<ComplisutraApiResponse> createYear(@Valid @RequestBody YearDto yearDto) throws ComplisutraException;
    
    @GetMapping("/fetchYear")
    public ResponseEntity<ComplisutraApiResponse> fetchYear(@RequestParam Integer optionId) throws ComplisutraException;
    
    @Operation(
            summary = "Create Circular REST API",
            description = "REST API to create circulars"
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
    })
    @PostMapping("/createCircular")
    public ResponseEntity<ComplisutraApiResponse> createCircular(@Valid @RequestBody EntityCircularDto entityCircularDto)throws ComplisutraException;
    
    @GetMapping("/fetchCirculars")
    public ResponseEntity<ComplisutraApiResponse> fetchCirculars(@RequestParam Integer year,
   		 @RequestParam(value = "circularName", required = false) String circularName) throws ComplisutraException;
    
    @Operation(
            summary = "Create Obligations REST API",
            description = "REST API to createObligations"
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
    })
    
    @PostMapping("/createObligations")
    ResponseEntity<ComplisutraApiResponse> createObligations(@Valid @RequestBody CreateObligationsRequest request) throws ComplisutraException;
    
    @PostMapping(value ="/extractCircularData",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<ComplisutraApiResponse> extractCircularData(@Valid @RequestParam("file") MultipartFile file )throws ComplisutraException;
    
}

