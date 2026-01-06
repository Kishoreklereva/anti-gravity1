package com.complisutra.incident.app.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.incident.app.service.model.IncidentDto;
import com.complisutra.incident.app.service.model.IncidentResponseDto;
import com.complisutra.incident.app.service.model.IncidentStatusResponse;

public interface IIncidentService {
    IncidentResponseDto createIncident(IncidentDto incidentDto) throws ComplisutraException;
    IncidentResponseDto updateIncident(IncidentDto incidentDto) throws ComplisutraException;
    IncidentResponseDto findIncidentById(int incidentID) throws ComplisutraException ;
    IncidentStatusResponse findAllIncident(Integer pageNo, Integer pageSize, String[] status,String incidentSerialNo,Integer organisationID,Integer departmentID,Integer branchID) throws ComplisutraException;

    boolean inActiveIncident(int incidentID) throws ComplisutraException;

}
