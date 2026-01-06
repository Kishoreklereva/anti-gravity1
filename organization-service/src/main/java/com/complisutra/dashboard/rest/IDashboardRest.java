package com.complisutra.dashboard.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.control.app.service.model.ControlDto;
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
        name = "CRUD REST APIs for  Dasjboard in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE  Dashboard"
)
@RequestMapping(path = "${complisutra.api.url}/v1/dashboard", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IDashboardRest {


    @Operation(
            summary = "Fetch Dashboard Details REST API",
            description = "REST API to fetch data by input parameters"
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
    @GetMapping("/dashboard-data")
    public ResponseEntity<ComplisutraApiResponse> dashboardData(@RequestParam(required = true, name = "organisationID") Integer organisationID, @RequestParam(required = false, name = "departmentName") String departmentName,
            @RequestParam(required = true, name = "fromDate") String fromDate, @RequestParam(required = true, name = "toDate") String toDate)  throws ComplisutraException;



}
