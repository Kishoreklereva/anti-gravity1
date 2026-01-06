package com.complisutra.assessment.operationalrisk.rest;

import com.complisutra.assessment.operationalrisk.app.services.RiskControlAssessmentService;
import com.complisutra.assessment.operationalrisk.app.services.model.requestDto.RiskControlMatrixReqDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
@EnableMethodSecurity
public class RiskControlAssessmentRest implements  IRiskControlAssessmentRest{

    @Autowired
    RiskControlAssessmentService riskControlAssessmentService;

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','RCSA_CREATOR')")
    public ResponseEntity<ComplisutraApiResponse> createRiskControlMatrix(RiskControlMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException {
        riskControlAssessmentService.createRiskControlMatrix(riskControlMatrixReqDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("RCSA is Created !!")
                        .data(riskControlMatrixReqDto)
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','RCSA_CREATOR','RCSA_ASSESSER','RCSA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> updateRiskControlMatrix(RiskControlMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException {
        riskControlAssessmentService.updateRiskControlMatrix(riskControlMatrixReqDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("RCSA is Updated !!")
                        .data(riskControlMatrixReqDto)
                        .build());
    }
    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','RCSA_CREATOR')")
    public ResponseEntity<ComplisutraApiResponse> fetchByID(Integer organisationID, Integer departmentID, Integer productID, Integer processID) throws ComplisutraException {
     return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskControlAssessmentService.fetchByID(organisationID,departmentID,productID,processID))
                        .build());

    }
    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','RCSA_CREATOR')")
    public ResponseEntity<ComplisutraApiResponse> getProcessesByProduct(Integer productID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskControlAssessmentService.findProcessByProduct(productID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','RCSA_CREATOR')")
    public ResponseEntity<ComplisutraApiResponse> getDepartmentByproduct(Integer departmentID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskControlAssessmentService.findDeptByProduct(departmentID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','RCSA_CREATOR','RCSA_ASSESSER','RCSA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchRCSAByID(int riskControlMatrixID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskControlAssessmentService.findRiskControlMatrixRiskID(riskControlMatrixID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','RCSA_CREATOR','RCSA_ASSESSER','RCSA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchAllRCSA(Integer pageNo, Integer pageSize, String status, String rcsaSerialNo,
                                                               Integer organisationID  ,Integer departmentID, String startDate, String endDate) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(riskControlAssessmentService.findAllRcsa(pageNo, pageSize, status.split(","),rcsaSerialNo,organisationID,departmentID, startDate, endDate))
                        .build());
    }


    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','RCSA_ASSESSER')")
    public ResponseEntity<ComplisutraApiResponse> performRCSA(Integer riskControlMatrixID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .message("RCSA Performed!")
                        .data(riskControlAssessmentService.performRCSA(riskControlMatrixID))
                        .build());
    }

/**
*
   * @param riskControlMatrixID
   * @return
 * @throws ComplisutraException
*/
    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','RCSA_ASSESSER')")
    public ResponseEntity<ComplisutraApiResponse> getRCSAResult(Integer riskControlMatrixID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .message("RCSA Performed!")
                        .data(riskControlAssessmentService.getRCSAResult(riskControlMatrixID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','RCSA_ASSESSER','RCSA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> inActive(Integer riskControlMatrixID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("RCSA is deactivated")
                        .data(riskControlAssessmentService.inActive(riskControlMatrixID))
                        .build());
    }


}
