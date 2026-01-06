package com.complisutra.process.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.process.app.services.ProcessService;
import com.complisutra.process.app.services.model.requestDto.ProcessDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
@EnableMethodSecurity
public class ProcessRest implements IProcessRest{

    @Autowired
    private ProcessService processService;

    @Override
    public ResponseEntity<ComplisutraApiResponse> createProcess(ProcessDto processDto) throws ComplisutraException {

        processService.createProcess(processDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Process is Created !!")
                        .data(processDto)
                        .build());

    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> updateProcess(ProcessDto processDto) throws ComplisutraException {
        processService.updateProcess(processDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                        .message("Process is Updated!!")
                        .data(processDto)
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchProcessDetailsByID(int processID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.findProcessByID(processID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchAllProcess(Integer pageNo, Integer pageSize, String status, String processSerialNo, String processName, String productName, String organisationName,Integer organisationID) throws ComplisutraException {
    return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(processService.findAllProcess(pageNo, pageSize, status.split(","),processSerialNo,processName,productName,organisationName,organisationID))
                        .build());
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','PROCESS_CREATOR','PROCESS_VALIDATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveProcess(int processID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .message("Process is  In-Active")
                        .httpStatus(HttpStatus.OK)
                        .data(processService.inActiveProcess(processID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchValidatorProcess(Integer pageNo, Integer pageSize, String status, String processSerialNo, String processName, String productName, String organisationName,Integer organisationID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.findValidatorProcess(pageNo, pageSize, status.split(","),processSerialNo,processName,productName,organisationName,organisationID))
                        .build());
    }


    @Override
    public ResponseEntity<ComplisutraApiResponse> createValidatorProcess(ProcessDto processDto) throws ComplisutraException {
        processService.validateProcess(processDto);
        String message;
        message = "Process is " + (processDto.getStatus().equalsIgnoreCase("APPROVED") ? "approved" : "rejected");

        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(processDto.getProcessID()))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(processDto.getOrganisationID()))
                        .message(message)
                        .data(processDto)
                        .build());

    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> modifyProcess(ProcessDto processDto) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Process is  modified")
                        .data(processService.modifyProcess(processDto))
                        .build());
    }


    @Override
    public ResponseEntity<ComplisutraApiResponse> getConfigurableMaster(int parentID,String key,int organisationID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.getConfigurableMaster(parentID,key,organisationID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> getStatusCount() throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.getStatusCount())
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchProcessDetailByID(int processID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.findProcessByID(processID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> getValidatorStatusCount() throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.getStatusCount())
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> getValidatorConfigurableMaster(int parentID, String key,int organisationID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.getConfigurableMaster(parentID,key,organisationID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> getSubProcess(Integer processID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.getSubProcess(processID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> getProcesses(Integer processID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.getProcess(processID))
                        .build());
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','PROCESS_CREATOR','PROCESS_VALIDATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> getSummary(Integer processID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.getProcessSummary(processID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchCircular(Integer departmentID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(processService.fetchCircular(departmentID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> inActivesubProcess(int subProcessID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .message("SubProcess is In-Active")
                        .httpStatus(HttpStatus.OK)
                        .data(processService.inActiveSubProcess(subProcessID))
                        .build());
    }
}
