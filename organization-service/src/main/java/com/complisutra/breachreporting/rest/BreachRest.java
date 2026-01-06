package com.complisutra.breachreporting.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.breachreporting.app.service.BreachService;
import com.complisutra.breachreporting.app.service.model.ActionDto;
import com.complisutra.breachreporting.app.service.model.BreachRequestDto;
import com.complisutra.breachreporting.app.service.model.BreachResponseDto;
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
public class BreachRest implements IBreachRest {
    @Autowired
    BreachService issueService;

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','BREACH_CREATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> createBreach(BreachRequestDto breachRequestDto) throws ComplisutraException {
        BreachResponseDto createdIssue = issueService.createBreach(breachRequestDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Breach is Created !!")
                        .data(createdIssue)
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','BREACH_CREATOR','BREACH_ACCEPTOR','BREACH_REJECTOR')")
    public ResponseEntity<ComplisutraApiResponse> updateBreach(BreachRequestDto breachRequestDto) throws ComplisutraException {
        BreachResponseDto createdIssue = issueService.updateBreach(breachRequestDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Breach is Updated !!")
                        .data(createdIssue)
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','BREACH_CREATOR','BREACH_ACCEPTOR','BREACH_REJECTOR','BREACH_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchBreachById(Integer breachID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(issueService.findBreachById(breachID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','BREACH_CREATOR','BREACH_ACCEPTOR','BREACH_REJECTOR','BREACH_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchAll(Integer pageNo, Integer pageSize, String status, String breachNumber,Integer organisationID,String orgType) throws ComplisutraException {
    return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(issueService.findAllBreach(pageNo,pageSize,status.split(","),breachNumber,organisationID,orgType))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','BREACH_CREATOR','BREACH_ACCEPTOR','BREACH_REJECTOR','BREACH_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> inActiveBreach(Integer breachID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Breach is In-Active")
                        .data(issueService.inActiveBreach(breachID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','BREACH_ACCEPTOR')")
    public ResponseEntity<ComplisutraApiResponse> createAction( ActionDto actionDto) throws ComplisutraException {
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Action is Created !!")
                        .data(issueService.createAction(actionDto))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','BREACH_ACCEPTOR','BREACH_REJECTOR')")
    public ResponseEntity<ComplisutraApiResponse> updateAction(ActionDto actionDto) throws ComplisutraException {
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Action is Updated !!")
                        .data(issueService.updateAction(actionDto))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','BREACH_CREATOR','BREACH_ACCEPTOR','BREACH_APPROVER','BREACH_REJECTOR')")
    public ResponseEntity<ComplisutraApiResponse> fetchActionById(Integer breachID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(issueService.findActionByBreachId(breachID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','BREACH_ACCEPTOR','BREACH_APPROVER','BREACH_REJECTOR')")
    public ResponseEntity<ComplisutraApiResponse> inActiveAction(Integer actionID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Action is In-Active")
                        .data(issueService.inActiveAction(actionID))
                        .build());
    }
}
