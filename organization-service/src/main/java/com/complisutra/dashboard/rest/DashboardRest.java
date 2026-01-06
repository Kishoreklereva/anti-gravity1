package com.complisutra.dashboard.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.dashboard.app.service.DashboardService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
public class DashboardRest implements IDashboardRest {

    @Autowired
    private DashboardService dashboardService;
/**
*
   * @param organisationID
   * @param departmentName
   * @param fromDate
   * @param toDate
   * @return
 * @throws ComplisutraException
*/
    @Override
    public ResponseEntity<ComplisutraApiResponse> dashboardData(Integer organisationID, String departmentName, String fromDate, String toDate) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(dashboardService.dashboardData(organisationID, departmentName, fromDate, toDate))
                        .build());
    }
}
