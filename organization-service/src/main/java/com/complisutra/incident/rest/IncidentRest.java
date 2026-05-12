package com.complisutra.incident.rest;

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
public class IncidentRest implements IIncidentRest {

    @Autowired
    private IncidentService incidentService;

    // ============================================================
    // SAVE AS DRAFT
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','DEFAULT_USER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> saveAsDraft(IncidentDto incidentDto)
            throws ComplisutraException {

        IncidentResponseDto draftIncident =
                incidentService.saveAsDraft(incidentDto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(HttpStatus.CREATED)
                        .message("Incident Saved As Draft !!")
                        .data(draftIncident)
                        .build());
    }

    // ============================================================
    // UPDATE DRAFT
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','DEFAULT_USER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> updateDraft(IncidentDto incidentDto)
            throws ComplisutraException {

        IncidentResponseDto updatedDraft =
                incidentService.updateDraft(incidentDto);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(HttpStatus.OK)
                        .message("Draft Updated Successfully !!")
                        .data(updatedDraft)
                        .build());
    }

    // ============================================================
    // SUBMIT DRAFT
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','DEFAULT_USER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> submitDraft(Integer incidentID)
            throws ComplisutraException {

        IncidentResponseDto submittedDraft =
                incidentService.submitDraft(incidentID);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(HttpStatus.OK)
                        .message("Draft Submitted Successfully !!")
                        .data(submittedDraft)
                        .build());
    }

    // ============================================================
    // CREATE INCIDENT
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','DEFAULT_USER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> createIncident(IncidentDto incidentDto)
            throws ComplisutraException {

        IncidentResponseDto createdIncident =
                incidentService.createIncident(incidentDto);

        return ResponseEntity.status(
                        ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(
                                ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Incident is Created !!")
                        .data(createdIncident)
                        .build());
    }

    // ============================================================
    // UPDATE INCIDENT
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','INCIDENT_VALIDATOR','INCIDENT_APPROVER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> updateIncident(IncidentDto incidentDto)
            throws ComplisutraException {

        IncidentResponseDto updatedIncident =
                incidentService.updateIncident(incidentDto);

        return ResponseEntity.status(
                        ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(
                                ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                        .message("Incident Updated!!")
                        .data(updatedIncident)
                        .build());
    }

    // ============================================================
    // FETCH INCIDENT BY ID
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','INCIDENT_VALIDATOR','INCIDENT_APPROVER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchIncidentById(Integer incidentID)
            throws ComplisutraException {

        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(HttpStatus.OK)
                        .data(incidentService.findIncidentById(incidentID))
                        .build());
    }

    // ============================================================
    // FETCH ALL INCIDENTS
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','INCIDENT_VALIDATOR','INCIDENT_APPROVER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchAll(Integer pageNo,
                                                           Integer pageSize,
                                                           String status,
                                                           String incidentSerialNo,
                                                           Integer organisationID,
                                                           Integer departmentID,
                                                           Integer branchID)
            throws ComplisutraException {

        String[] statusArray = (status != null && !status.isEmpty())
                ? status.split(",")
                : new String[]{
                "DRAFT",
                "CREATED",
                "VALIDATED",
                "APPROVED",
                "REVALIDATION"
        };

        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(HttpStatus.OK)
                        .data(
                                incidentService.findAllIncident(
                                        pageNo,
                                        pageSize,
                                        statusArray,
                                        incidentSerialNo,
                                        organisationID,
                                        departmentID,
                                        branchID
                                )
                        )
                        .build());
    }

    // ============================================================
    // INACTIVE INCIDENT
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_CREATOR','INCIDENT_VALIDATOR','INCIDENT_APPROVER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveIncident(Integer incidentID)
            throws ComplisutraException {

        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(HttpStatus.OK)
                        .message("Incident is In-Active")
                        .data(incidentService.inActiveIncident(incidentID))
                        .build());
    }

    // ============================================================
    // VALIDATOR APPROVE
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_VALIDATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> approveByValidator(Integer incidentID)
            throws ComplisutraException {

        IncidentResponseDto response =
                incidentService.approveByValidator(incidentID);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(HttpStatus.OK)
                        .message("Incident Validated Successfully")
                        .data(response)
                        .build());
    }

    // ============================================================
    // VALIDATOR REJECT
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_VALIDATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> rejectByValidator(Integer incidentID)
            throws ComplisutraException {

        IncidentResponseDto rejected =
                incidentService.rejectByValidator(incidentID);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(HttpStatus.OK)
                        .message("Incident Rejected By Validator")
                        .data(rejected)
                        .build());
    }

    // ============================================================
    // APPROVER APPROVE
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_APPROVER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> approveIncident(Integer incidentID)
            throws ComplisutraException {

        IncidentResponseDto approvedIncident =
                incidentService.approveIncident(incidentID);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(HttpStatus.OK)
                        .message("Incident Approved Successfully")
                        .data(approvedIncident)
                        .build());
    }

    // ============================================================
    // APPROVER REJECT
    // ============================================================

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','INCIDENT_APPROVER')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> rejectByApprover(Integer incidentID)
            throws ComplisutraException {

        IncidentResponseDto rejectedIncident =
                incidentService.rejectByApprover(incidentID);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder()
                        .success(true)
                        .httpStatus(HttpStatus.OK)
                        .message("Incident Rejected By Approver")
                        .data(rejectedIncident)
                        .build());
    }
}