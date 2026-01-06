package com.complisutra.incident.rest;

import com.complisutra.circular.app.service.model.CircularResponseDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.incident.app.service.IncidentService;
import com.complisutra.incident.app.service.model.IncidentDto;
import com.complisutra.incident.app.service.model.IncidentResponseDto;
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
public class IncidentRest implements IIncidentRest{
    @Autowired
    private IncidentService incidentService;
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','DEFAULT_USER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> createIncident(IncidentDto incidentDto) throws ComplisutraException {
        IncidentResponseDto createdIncident = incidentService.createIncident(incidentDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Incident is Created !!")
                        .data(createdIncident)
                        .build());
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','INCIDENT_VALIDATOR','INCIDENT_APPROVER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> updateIncident(IncidentDto incidentDto) throws ComplisutraException {
        IncidentResponseDto updatedIncident = incidentService.updateIncident(incidentDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                        .message("Incident Updated!!")
                        .data(updatedIncident)
                        .build());
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','INCIDENT_VALIDATOR','INCIDENT_APPROVER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchIncidentById(Integer incidentID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(incidentService.findIncidentById(incidentID))
                        .build());
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','INCIDENT_VALIDATOR','INCIDENT_APPROVER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchAll(Integer pageNo, Integer pageSize, String status,String incidentSerialNo,Integer organisationID,Integer departmentID,Integer branchID) throws ComplisutraException {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                            .data(incidentService.findAllIncident(pageNo,pageSize,status.split(","),incidentSerialNo,organisationID,departmentID,branchID))
                            .build());
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','INCIDENT_VALIDATOR','INCIDENT_APPROVER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveIncident(Integer incidentID) throws ComplisutraException {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                            .httpStatus(HttpStatus.OK)
                            .message("Incident is In-Active")
                            .data(incidentService.inActiveIncident(incidentID))
                            .build());
        }
}
