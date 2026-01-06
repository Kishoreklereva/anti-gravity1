package com.complisutra.control.app.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.control.app.service.model.ControlDto;
import com.complisutra.control.app.service.model.ControlResponseDto;
import com.complisutra.control.app.service.model.RiskControlMappingResponseDto;


import java.util.List;

public interface IControlService {

	ControlDto createControl(ControlDto controlDto) throws ComplisutraException;
    ControlResponseDto updateControl(ControlDto controlDto) throws ComplisutraException;

    ControlDto findControlById(int controlID) throws ComplisutraException;

    List<ControlResponseDto> findAllControl(Integer pageNo, Integer pageSize,String controlCategory) throws ComplisutraException;

    boolean inActiveControl(int controlID) throws ComplisutraException;
    List<RiskControlMappingResponseDto> getRiskControlDescription(Integer referenceID,String referenceType) throws ComplisutraException;

    void riskControlMapping(int riskMappingID, int controlID) throws ComplisutraException;

    List<ControlResponseDto> findAllControlsForProcess(Integer referenceID,String referenceType) throws ComplisutraException;

    List<ControlResponseDto> fetchControlByRiskID(Integer riskID) throws ComplisutraException;

    boolean inActiveRiskControlMapping(Integer riskID, Integer controlID) throws ComplisutraException;

}
