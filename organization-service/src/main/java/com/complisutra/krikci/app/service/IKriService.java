package com.complisutra.krikci.app.service;

import com.complisutra.assessment.selfcertification.app.services.model.responseDto.SCStatusRespDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.krikci.app.service.model.KriDto;
import com.complisutra.krikci.app.service.model.KriInterpretationDto;
import com.complisutra.krikci.app.service.model.KriResponseDto;
import com.complisutra.krikci.app.service.model.KriStatusRespDto;
import com.complisutra.risk.app.service.model.RiskResponseDto;


import java.util.List;

public interface IKriService {
    KriDto createKri(KriDto kriDto) throws ComplisutraException;
    KriDto updateKri(KriDto kriDto) throws ComplisutraException;
    KriResponseDto fetchKriById(int kriID) throws ComplisutraException;
    List<RiskResponseDto> findRiskById(int riskID) throws ComplisutraException;
    KriInterpretationDto calculateInterpretation(Integer kriValue, String kriValueIndicator) throws ComplisutraException;

    KriStatusRespDto fetchAllKri(Integer pageNo, Integer pageSize, String[] status, String kriSerialNo, Integer organisationID,Integer departmentID) throws ComplisutraException;

    boolean inActiveKri(int kriID) throws ComplisutraException;

}
