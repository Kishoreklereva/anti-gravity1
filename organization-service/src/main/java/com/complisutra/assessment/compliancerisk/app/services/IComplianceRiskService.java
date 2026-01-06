package com.complisutra.assessment.compliancerisk.app.services;

import com.complisutra.assessment.compliancerisk.app.services.model.requestDto.ComplianceRiskControlMatrixReqDto;
import com.complisutra.assessment.compliancerisk.app.services.model.responseDto.CRARespDto;
import com.complisutra.assessment.compliancerisk.app.services.model.responseDto.CRAResultResponse;
import com.complisutra.assessment.compliancerisk.app.services.model.responseDto.CRAStatusRespDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.groupcircular.app.service.model.GroupCircularResponseDto;

import java.util.List;

public interface IComplianceRiskService {
    ComplianceRiskControlMatrixReqDto createRiskControlMatrix(ComplianceRiskControlMatrixReqDto complianceRiskControlMatrixReqDto) throws ComplisutraException;

    ComplianceRiskControlMatrixReqDto updateRiskControlMatrix(ComplianceRiskControlMatrixReqDto complianceRiskControlMatrixReqDto) throws ComplisutraException;

    List<GroupCircularResponseDto> fetchCircularByGcAndThemeID(Integer themeID, Integer organisationID) throws ComplisutraException;

    CRARespDto findComplianceRiskControlMatrixRiskID(int complianceRiskControlMatrixID) throws ComplisutraException;

    CRAStatusRespDto findAllRcsa(Integer pageNo, Integer pageSize, String[] status, String craSerialNo, Integer organisationID, Integer departmentID, String startDate, String endDate) throws ComplisutraException;

    ComplianceRiskControlMatrixReqDto fetchByID(Integer organisationID, Integer departmentID, Integer themeID, Integer groupCircularID, Integer circularID) throws ComplisutraException;

    String performCRA(Integer complianceRiskControlMatrixID) throws ComplisutraException;
    CRAResultResponse getCRAResult(int complianceRiskControlMatrixID) throws ComplisutraException;

    boolean inActive(int complianceRiskControlMatrixID) throws ComplisutraException;


}
