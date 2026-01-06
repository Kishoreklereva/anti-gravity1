package com.complisutra.assessment.selfcertification.rest;

import com.complisutra.assessment.selfcertification.app.services.model.requestDto.SelfCertificationMatrixReqDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.assessment.selfcertification.app.services.SelfCertificationService;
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
public class SelfCertificationRest implements ISelfCertificationRest {
    @Autowired
    private SelfCertificationService selfCertificationService;


    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCA_CREATOR')")
    public ResponseEntity<ComplisutraApiResponse> createSelfCertificationMatrix(SelfCertificationMatrixReqDto selfCertificationMatrixReqDto) throws ComplisutraException {
        selfCertificationService.createSelfCertificationMatrix(selfCertificationMatrixReqDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Self Certification is Created!!")
                        .data(selfCertificationMatrixReqDto)
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCA_CREATOR','SCA_ASSESSER','SCA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> updateSelfCertificationMatrix(SelfCertificationMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException {
        selfCertificationService.updateSelfCertificationMatrix(riskControlMatrixReqDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Self Certification is updated!!")
                        .data(riskControlMatrixReqDto)
                        .build());
    }


    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCA_CREATOR','SCA_ASSESSER','SCA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchSelfCertificationByID(int selfCertificationMatrixID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(selfCertificationService.fetchSelfCertificationByID(selfCertificationMatrixID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCA_CREATOR','SCA_ASSESSER','SCA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchAllSelfCertification(Integer pageNo, Integer pageSize, String status, String scaSerialNo, Integer organisationID, Integer departmentID, String startDate, String endDate) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(selfCertificationService.fetchAllSelfCertification(pageNo,  pageSize,   status.split(","),  scaSerialNo,  organisationID,  departmentID,  startDate,  endDate))
                        .build());
    }


/**
* 
   * @param selfCertificationMatrixID
   * @return
 * @throws ComplisutraException
*/
    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCA_CREATOR','SCA_ASSESSER','SCA_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> inActiveSelfCertification(int selfCertificationMatrixID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(selfCertificationService.inActiveSelfCertification(selfCertificationMatrixID))
                        .build());
    }
}
