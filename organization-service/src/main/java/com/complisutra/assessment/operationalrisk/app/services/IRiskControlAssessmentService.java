package com.complisutra.assessment.operationalrisk.app.services;

import com.complisutra.assessment.operationalrisk.app.services.model.requestDto.RiskControlMatrixReqDto;
import com.complisutra.assessment.operationalrisk.app.services.model.responseDto.RCSAResultResponse;
import com.complisutra.assessment.operationalrisk.app.services.model.responseDto.RcsaRespDto;
import com.complisutra.assessment.operationalrisk.app.services.model.responseDto.RcsaStatusResponse;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.process.app.services.model.responseDto.ProcessResponseDto;
import com.complisutra.product.app.services.model.ProductResponseDto;

import java.util.List;

public interface IRiskControlAssessmentService {
    RiskControlMatrixReqDto createRiskControlMatrix(RiskControlMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException;
    RiskControlMatrixReqDto updateRiskControlMatrix(RiskControlMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException;
    RiskControlMatrixReqDto fetchByID(Integer organisationID, Integer departmentID, Integer productID, Integer processID) throws ComplisutraException;
    List<ProcessResponseDto> findProcessByProduct(int productID) throws ComplisutraException;
    List<ProductResponseDto> findDeptByProduct(int productID) throws ComplisutraException;
    RcsaRespDto findRiskControlMatrixRiskID(int riskControlMatrixRiskID) throws ComplisutraException;
    RcsaStatusResponse findAllRcsa(Integer pageNo, Integer pageSize, String[] status, String rcsaSerialNo, Integer organisationID, Integer departmentID, String startDate, String endDate) throws ComplisutraException;
    String performRCSA(Integer riskControlMatrixID) throws ComplisutraException;

    boolean inActive(int riskControlMatrixID) throws ComplisutraException;

    public RCSAResultResponse getRCSAResult(int riskControlMatrixId) throws ComplisutraException;

}
