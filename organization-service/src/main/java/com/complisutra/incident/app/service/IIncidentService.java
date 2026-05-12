package com.complisutra.incident.app.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.incident.app.service.model.IncidentDto;
import com.complisutra.incident.app.service.model.IncidentResponseDto;
import com.complisutra.incident.app.service.model.IncidentStatusResponse;

public interface IIncidentService {

    // ================= SAVE AS DRAFT =================

    IncidentResponseDto saveAsDraft(IncidentDto incidentDto)
            throws ComplisutraException;

    // ================= CREATE INCIDENT =================

    IncidentResponseDto createIncident(IncidentDto incidentDto)
            throws ComplisutraException;

    // ================= UPDATE INCIDENT =================

    IncidentResponseDto updateIncident(IncidentDto incidentDto)
            throws ComplisutraException;

    // ================= UPDATE DRAFT =================

    IncidentResponseDto updateDraft(IncidentDto incidentDto)
            throws ComplisutraException;

    // ================= SUBMIT DRAFT =================

    IncidentResponseDto submitDraft(Integer incidentID)
            throws ComplisutraException;

    // ================= FETCH BY ID =================

    IncidentResponseDto findIncidentById(Integer incidentID)
            throws ComplisutraException;

    // ================= FETCH ALL =================

    IncidentStatusResponse findAllIncident(
            Integer pageNo,
            Integer pageSize,
            String[] status,
            String incidentSerialNo,
            Integer organisationID,
            Integer departmentID,
            Integer branchID
    ) throws ComplisutraException;

    // ================= INACTIVE INCIDENT =================

    boolean inActiveIncident(Integer incidentID)
            throws ComplisutraException;

    // ================= VALIDATOR WORKFLOW =================

    IncidentResponseDto approveByValidator(Integer incidentID)
            throws ComplisutraException;

    IncidentResponseDto rejectByValidator(Integer incidentID)
            throws ComplisutraException;

    // ================= APPROVER WORKFLOW =================

    IncidentResponseDto approveIncident(Integer incidentID)
            throws ComplisutraException;

    IncidentResponseDto rejectByApprover(Integer incidentID)
            throws ComplisutraException;
}