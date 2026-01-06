package com.complisutra.assessment.selfcertification.app.services;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.assessment.selfcertification.app.services.model.requestDto.SelfCertificationMatrixReqDto;
import com.complisutra.assessment.selfcertification.app.services.model.responseDto.SelfCertificationResponseDto;
import com.complisutra.assessment.selfcertification.app.services.model.responseDto.SCStatusRespDto;

public interface ISelfCertificationService {
    SelfCertificationMatrixReqDto createSelfCertificationMatrix(SelfCertificationMatrixReqDto selfCertificationMatrixReqDto) throws ComplisutraException;

    SelfCertificationMatrixReqDto updateSelfCertificationMatrix(SelfCertificationMatrixReqDto selfCertificationMatrixReqDto) throws ComplisutraException;

    SelfCertificationResponseDto fetchSelfCertificationByID(int selfCertificationMatrixID) throws ComplisutraException;

    SCStatusRespDto fetchAllSelfCertification(Integer pageNo, Integer pageSize, String[] status, String craSerialNo, Integer organisationID, Integer departmentID, String startDate, String endDate) throws ComplisutraException;

    boolean inActiveSelfCertification(int selfCertificationMatrixID) throws ComplisutraException;


}
