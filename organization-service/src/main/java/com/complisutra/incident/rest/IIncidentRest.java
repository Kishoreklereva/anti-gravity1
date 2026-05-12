package com.complisutra.incident.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.incident.app.service.model.IncidentDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "CRUD REST APIs for Incident in Complisutra",
        description = "Incident workflow APIs (Creator → Validator → Approver)"
)
@RequestMapping(
        path = "${complisutra.api.url}/v1/incident",
        produces = {MediaType.APPLICATION_JSON_VALUE}
)
@Validated
public interface IIncidentRest {

    // ============================================================
    // SAVE AS DRAFT
    // ============================================================

    @PostMapping("/saveDraft")
    ResponseEntity<ComplisutraApiResponse> saveAsDraft(
            @Valid @RequestBody IncidentDto incidentDto
    ) throws ComplisutraException;

    // ============================================================
    // UPDATE DRAFT
    // ============================================================

    @PutMapping("/draft/update")
    ResponseEntity<ComplisutraApiResponse> updateDraft(
            @Valid @RequestBody IncidentDto incidentDto
    ) throws ComplisutraException;

    // ============================================================
    // SUBMIT DRAFT
    // ============================================================

    @PostMapping("/draft/submit")
    ResponseEntity<ComplisutraApiResponse> submitDraft(
            @RequestParam Integer incidentID
    ) throws ComplisutraException;

    // ============================================================
    // CREATE INCIDENT
    // ============================================================

    @PostMapping("/create")
    ResponseEntity<ComplisutraApiResponse> createIncident(
            @Valid @RequestBody IncidentDto incidentDto
    ) throws ComplisutraException;

    // ============================================================
    // UPDATE INCIDENT
    // ============================================================

    @PutMapping("/update")
    ResponseEntity<ComplisutraApiResponse> updateIncident(
            @Valid @RequestBody IncidentDto incidentDto
    ) throws ComplisutraException;

    // ============================================================
    // FETCH INCIDENT BY ID
    // ============================================================

    @GetMapping("/fetchByID")
    ResponseEntity<ComplisutraApiResponse> fetchIncidentById(
            @RequestParam Integer incidentID
    ) throws ComplisutraException;

    // ============================================================
    // FETCH ALL INCIDENTS
    // ============================================================

    @GetMapping("/fetchAllIncident")
    ResponseEntity<ComplisutraApiResponse> fetchAll(
            @RequestParam Integer pageNo,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String incidentSerialNo,
            @RequestParam(required = false) Integer organisationID,
            @RequestParam(required = false) Integer departmentID,
            @RequestParam(required = false) Integer branchID
    ) throws ComplisutraException;

    // ============================================================
    // INACTIVE INCIDENT
    // ============================================================

    @DeleteMapping("/inActive")
    ResponseEntity<ComplisutraApiResponse> inActiveIncident(
            @RequestParam Integer incidentID
    ) throws ComplisutraException;

    // ============================================================
    // VALIDATOR APPROVE
    // CREATED -> VALIDATED
    // ============================================================

    @PutMapping("/validator/approve")
    ResponseEntity<ComplisutraApiResponse> approveByValidator(
            @RequestParam Integer incidentID
    ) throws ComplisutraException;

    // ============================================================
    // VALIDATOR REJECT
    // CREATED -> REVALIDATION
    // ============================================================

    @PutMapping("/validator/reject")
    ResponseEntity<ComplisutraApiResponse> rejectByValidator(
            @RequestParam Integer incidentID
    ) throws ComplisutraException;

    // ============================================================
    // APPROVER APPROVE
    // VALIDATED -> APPROVED
    // ============================================================

    @PutMapping("/approver/approve")
    ResponseEntity<ComplisutraApiResponse> approveIncident(
            @RequestParam Integer incidentID
    ) throws ComplisutraException;

    // ============================================================
    // APPROVER REJECT
    // VALIDATED -> REVALIDATION
    // ============================================================

    @PutMapping("/approver/reject")
    ResponseEntity<ComplisutraApiResponse> rejectByApprover(
            @RequestParam Integer incidentID
    ) throws ComplisutraException;
}