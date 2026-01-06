package com.complisutra.assessment.compliancerisk.rest;

import com.complisutra.assessment.compliancerisk.app.services.ComplianceRiskService;
import com.complisutra.assessment.compliancerisk.app.services.model.requestDto.ComplianceRiskControlMatrixReqDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
public class ComplianceRiskRest implements IComplianceRiskRest{
    @Autowired
    private ComplianceRiskService complianceRiskService;


    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CRA_CREATOR')")
    public ResponseEntity<ComplisutraApiResponse> createComplianceRiskControlMatrix(ComplianceRiskControlMatrixReqDto complianceRiskControlMatrixReqDto) throws ComplisutraException {
        complianceRiskService.createRiskControlMatrix(complianceRiskControlMatrixReqDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("CRA is Created!!")
                        .data(complianceRiskControlMatrixReqDto)
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CRA_CREATOR','CRA_ASSESSER','CRA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> updateRiskControlMatrix(ComplianceRiskControlMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException {
        complianceRiskService.updateRiskControlMatrix(riskControlMatrixReqDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("CRA is Created!!")
                        .data(riskControlMatrixReqDto)
                        .build());
    }
    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','DEFAULT_USER','CRA_CREATOR','CRA_ASSESSER','CRA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchRisk(Integer themeID, Integer organisationID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(complianceRiskService.fetchCircularByGcAndThemeID(themeID,organisationID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CRA_CREATOR','CRA_ASSESSER','CRA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchCRAById(int complianceRiskControlMatrixID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(complianceRiskService.findComplianceRiskControlMatrixRiskID(complianceRiskControlMatrixID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CRA_CREATOR','CRA_ASSESSER','CRA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchAllCRA(Integer pageNo, Integer pageSize, String status, String craSerialNo, Integer organisationID, Integer departmentID, String startDate, String endDate) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(complianceRiskService.findAllRcsa(pageNo,  pageSize,   status.split(","),  craSerialNo,  organisationID,  departmentID,  startDate,  endDate))
                        .build());
    }



    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CRA_CREATOR','CRA_ASSESSER','CRA_APPROVER','DEFAULT_USER')")
    public ResponseEntity<ComplisutraApiResponse> fetchByID(Integer organisationID, Integer departmentID, Integer themeID, Integer groupCircularID, Integer circularID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(complianceRiskService.fetchByID(organisationID,departmentID,themeID,groupCircularID,circularID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CRA_CREATOR','CRA_ASSESSER','CRA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> performRCSA(Integer complianceRiskControlMatrixID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .message("CRA Performed!")
                        .data(complianceRiskService.performCRA(complianceRiskControlMatrixID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CRA_CREATOR','CRA_ASSESSER','CRA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> getCRAResult(Integer complianceRiskControlMatrixID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .message("RCSA Performed!")
                        .data(complianceRiskService.getCRAResult(complianceRiskControlMatrixID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CRA_CREATOR','CRA_ASSESSER','CRA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> inActive(Integer complianceRiskControlMatrixID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("RCSA is deactivated")
                        .data(complianceRiskService.inActive(complianceRiskControlMatrixID))
                        .build());
    }
}
