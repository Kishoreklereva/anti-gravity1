package com.complisutra.risk.app.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.risk.app.service.model.RiskDto;
import com.complisutra.risk.app.service.model.RiskMappingDto;
import com.complisutra.risk.app.service.model.RiskResponseDto;

import java.util.List;
import java.util.Optional;

public interface IRiskService {

    RiskDto createRisk(RiskDto riskDto) throws ComplisutraException;
    RiskDto updateRisk(RiskDto riskDto) throws ComplisutraException;

    RiskResponseDto findRiskById(int riskID) throws ComplisutraException;

    List<RiskResponseDto> findAllRisk(Integer pageNo, Integer pageSize, String riskDescription, String riskNumber, String riskCategory,String riskSubCategory, Integer processID, Integer circularID, Integer subProcessID, Integer regulationID) throws ComplisutraException;

    List<RiskResponseDto> findAllRiskForReference(String riskDescription,String riskNumber,String referenceType, Integer referenceID) throws ComplisutraException;

    RiskMappingDto createRiskMapping(RiskMappingDto riskMappingDto) throws ComplisutraException;
    List<RiskResponseDto> fetchProcessCircularRisk(Integer riskID,String referenceType, Integer referenceID) throws ComplisutraException;
    boolean inActiveRisk(int riskID) throws ComplisutraException;
    boolean inActiveRiskMapping(Integer riskID, String referenceType, Integer referenceID,Integer childReferenceID) throws ComplisutraException;
    List<RiskResponseDto> fetchProcessAndCircularByRiskID(Integer riskID, Integer processID, Integer subProcessID, Integer circularID, Integer regulationID, Integer organisationID, String riskCategory) throws ComplisutraException;
    List<RiskResponseDto> fetchAllIssueRisk(Integer riskID,String referenceType) throws ComplisutraException;
    
    Optional<RiskMappingDto> fetchRiskMapingId(Integer riskId, Integer regulationId) throws ComplisutraException;

}
