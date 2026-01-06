package com.complisutra.risk.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;

import com.complisutra.risk.app.service.RiskService;
import com.complisutra.risk.app.service.model.RiskDto;
import com.complisutra.risk.app.service.model.RiskMappingDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@EnableMethodSecurity
@SecurityRequirement(name = "complisutraapi")

public class RiskRest implements IRiskRest {

    @Autowired
    RiskService riskService;

    @Override
    public ResponseEntity<ComplisutraApiResponse> createRisk(RiskDto riskDto) throws ComplisutraException {
        riskService.createRisk(riskDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Risk Created")
                        .data(riskDto)
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> updateRisk(RiskDto riskDto) throws ComplisutraException {
        riskService.updateRisk(riskDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                        .message("Risk Updated!")
                        .data(riskDto)
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchRiskDetails(Integer riskID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskService.findRiskById(riskID))
                        .build());
    }


    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchRisk( String riskDescription, String riskNumber, String referenceType, Integer referenceID) throws ComplisutraException {
     return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskService.findAllRiskForReference(riskDescription,riskNumber,referenceType,referenceID))
                        .build());
    }
    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveRisk(int riskID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Risk is In-Active")
                        .data(riskService.inActiveRisk(riskID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveRiskMapping(Integer riskID, String referenceType, Integer referenceID,Integer childReferenceID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("RiskMapping is In-Active")
                        .data(riskService.inActiveRiskMapping(riskID,referenceType,referenceID,childReferenceID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchRisk(Integer pageNo, Integer pageSize, String riskDescription, String riskNumber, String riskCategory, String riskSubCategory, Integer processID, Integer circularID, Integer subProcessID, Integer regulationID) throws ComplisutraException {
    return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskService.findAllRisk(pageNo,pageSize,riskDescription,riskNumber,riskCategory,riskSubCategory,processID,circularID,subProcessID,regulationID))
                        .build());
    }
    @Override
    public ResponseEntity<ComplisutraApiResponse> createRiskMapping(RiskMappingDto riskMappingDto) throws ComplisutraException {
    riskService.createRiskMapping(riskMappingDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Risk Mapping is Created")
                        .data(riskMappingDto)
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchProcessCircularRisk(Integer riskID,String referenceType, Integer referenceID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskService.fetchProcessCircularRisk(riskID,referenceType,referenceID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchProcessAndCircularByRiskID(Integer riskID, Integer processID, Integer subProcessID,
                                                                                  Integer circularID, Integer regulationID, Integer organisationID, String riskCategory) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskService.fetchProcessAndCircularByRiskID(riskID,processID,subProcessID,circularID,regulationID, organisationID, riskCategory))
                        .build());
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','ISSUE_CREATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchAllIssueRisk(Integer riskID,String referenceType) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskService.fetchAllIssueRisk(riskID,referenceType))
                        .build());
    }
    
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchRiskMapingId( Integer riskID,  Integer regulationId)  throws ComplisutraException{
    	return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(riskService.fetchRiskMapingId(riskID,regulationId))
                        .build());
    }

    
    
}
