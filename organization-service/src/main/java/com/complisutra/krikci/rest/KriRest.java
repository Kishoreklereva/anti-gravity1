package com.complisutra.krikci.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.krikci.app.service.KriService;
import com.complisutra.krikci.app.service.model.KriDto;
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
public class KriRest implements IKriRest {
    @Autowired
    KriService kriService;

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','KRI_CREATOR')")
    public ResponseEntity<ComplisutraApiResponse> createKri(KriDto kriDto) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(kriService.createKri(kriDto))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','KRI_CREATOR','KRI_ASSESSER','KRI_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> updateIssue(KriDto kriDto) throws ComplisutraException {
        kriService.updateKri(kriDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Kri is updated!!")
                        .data(kriDto)
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','KRI_CREATOR','KRI_ASSESSER','KRI_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchRiskDetails(Integer riskID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(kriService.findRiskById(riskID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','KRI_CREATOR','KRI_ASSESSER','KRI_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchKriById(Integer kriID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(kriService.fetchKriById(kriID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','KRI_CREATOR','KRI_ASSESSER','KRI_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> calculateInterpretation(Integer kriValue, String kriValueIndicator) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(kriService.calculateInterpretation(kriValue,kriValueIndicator))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','KRI_CREATOR','KRI_ASSESSER','KRI_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchAllSelfCertification(Integer pageNo, Integer pageSize, String status, String kriSerialNo, Integer organisationID, Integer departmentID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(kriService.fetchAllKri(pageNo,  pageSize,   status.split(","),  kriSerialNo, organisationID, departmentID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','KRI_CREATOR','KRI_ASSESSER','KRI_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> inActiveKri(Integer kriID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(kriService.inActiveKri(kriID))
                        .build());
    }
}
