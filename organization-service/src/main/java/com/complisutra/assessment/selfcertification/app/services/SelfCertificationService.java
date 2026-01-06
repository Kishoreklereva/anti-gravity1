package com.complisutra.assessment.selfcertification.app.services;

import static com.complisutra.common.constants.EmailEvents.*;
import static com.complisutra.common.constants.TokenConstant.SCA;

import com.complisutra.assessment.selfcertification.app.domain.entity.SelfCertificationMatrix;
import com.complisutra.assessment.selfcertification.app.domain.entity.SelfCertificationMatrixRisk;
import com.complisutra.assessment.selfcertification.app.domain.repository.SelfCertificationMatrixRepository;
import com.complisutra.assessment.selfcertification.app.domain.repository.SelfCertificationMatrixRiskRepository;
import com.complisutra.assessment.selfcertification.app.services.model.requestDto.SelfCertificationControlDto;
import com.complisutra.assessment.selfcertification.app.services.model.requestDto.SelfCertificationMatrixReqDto;
import com.complisutra.assessment.selfcertification.app.services.model.requestDto.SelfCertificationRiskDto;
import com.complisutra.assessment.selfcertification.app.services.model.responseDto.SCStatusRespDto;
import com.complisutra.assessment.selfcertification.app.services.model.responseDto.SelfCertificationResponseDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.process.app.services.model.StatusType;
import java.util.*;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SelfCertificationService extends AbstractApplicationService implements ISelfCertificationService {

    @Autowired
    SelfCertificationMatrixRepository selfCertificationRepository;

    @Autowired
    SelfCertificationMatrixRiskRepository selfCertificationMatrixRiskRepository;

    @Autowired
    private TokenService tokenService;
    private final String moduleName = "SCA";



    @Override
    @Transactional
    public SelfCertificationMatrixReqDto createSelfCertificationMatrix(SelfCertificationMatrixReqDto selfCertificationMatrixReqDto) throws ComplisutraException {
        SelfCertificationMatrix selfCertificationMatrix = new SelfCertificationMatrix();
        ClazzAssembler.dtoToEntityMapping(selfCertificationMatrixReqDto,selfCertificationMatrix);
        selfCertificationMatrix.setActive(Boolean.TRUE);
        if (StringUtils.equals(selfCertificationMatrixReqDto.getStatus(), StatusType.PUBLISHED.toString())) {
            String serialNo = tokenService.generateToken(SCA,selfCertificationMatrixReqDto.getOrganisationID()).getToken();
            selfCertificationMatrix.setScSerialNo(serialNo);
        }
        selfCertificationRepository.save(selfCertificationMatrix);
        for (SelfCertificationRiskDto riskDto : selfCertificationMatrixReqDto.getRisks()) {
            SelfCertificationMatrixRisk risk = new SelfCertificationMatrixRisk();
            risk.setSelfCertificationMatrixID(selfCertificationMatrix.getSelfCertificationMatrixID());
            risk.setRiskID(riskDto.getRiskID());
            risk.setCircularID(riskDto.getCircularID());
            selfCertificationMatrixRiskRepository.save(risk);

        }
        ClazzAssembler.entityToDtoMapping(selfCertificationMatrix, selfCertificationMatrixReqDto);
        if (!StringUtils.isBlank(selfCertificationMatrix.getScSerialNo())){
            //notification to assesser
            String [] role ={"SCA_ASSESSER"};
            sendNotificationToAssesser(role,SCA_PUBLISHED,selfCertificationMatrix.getCreatedAt(),selfCertificationMatrix.getCreatedBy(),moduleName, selfCertificationMatrix.getOrganisationID());
//            sendNotificationToUser(role, SCA_PUBLISHED);
        }
        return selfCertificationMatrixReqDto;
    }

    @Override
    @Transactional
    public SelfCertificationMatrixReqDto updateSelfCertificationMatrix(SelfCertificationMatrixReqDto selfCertificationMatrixReqDto) throws ComplisutraException {
        SelfCertificationMatrix updatedRiskControlMatrix = selfCertificationRepository.findById(selfCertificationMatrixReqDto.getSelfCertificationMatrixID())
                .orElseThrow(() -> new ResourceNotFoundException("craID", "craID", selfCertificationMatrixReqDto.getSelfCertificationMatrixID() + ""));
        String previousStatus = updatedRiskControlMatrix.getStatus();
        ClazzAssembler.dtoToEntityMapping(selfCertificationMatrixReqDto, updatedRiskControlMatrix);

        if (StringUtils.equals(selfCertificationMatrixReqDto.getStatus(), StatusType.PUBLISHED.toString())
                && StringUtils.isBlank(updatedRiskControlMatrix.getScSerialNo())
        ) {
            String serialNo = tokenService.generateToken(SCA,selfCertificationMatrixReqDto.getOrganisationID()).getToken();
            updatedRiskControlMatrix.setScSerialNo(serialNo);
        }else if (StringUtils.equals(selfCertificationMatrixReqDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.ASSESSED.toString())
        ) {
            updatedRiskControlMatrix.setStatus(StatusType.PUBLISHED.toString());
        }
        selfCertificationRepository.save(updatedRiskControlMatrix);

        selfCertificationMatrixRiskRepository.deleteSelfCertificationRisk(updatedRiskControlMatrix.getSelfCertificationMatrixID());

        for (SelfCertificationRiskDto riskDto : selfCertificationMatrixReqDto.getRisks()) {
            SelfCertificationMatrixRisk risk = new SelfCertificationMatrixRisk();
            risk.setSelfCertificationMatrixID(updatedRiskControlMatrix.getSelfCertificationMatrixID());
            risk.setRiskID(riskDto.getRiskID());
            risk.setCircularID(riskDto.getCircularID());
            risk.setSelfCertificationRating(riskDto.getSelfCertificationRating());
            risk.setBreachID(riskDto.getBreachID() != null ? riskDto.getBreachID() : 0);
            selfCertificationMatrixRiskRepository.save(risk);
        }
        if (StringUtils.equalsIgnoreCase(updatedRiskControlMatrix.getStatus(),StatusType.PUBLISHED.toString())){
            //notification to assesser
            String [] role ={"SCA_ASSESSER"};
            sendNotificationToAssesser(role,SCA_PUBLISHED,updatedRiskControlMatrix.getCreatedAt(),updatedRiskControlMatrix.getCreatedBy(),moduleName, updatedRiskControlMatrix.getOrganisationID());
//            sendNotificationToUser(role, SCA_PUBLISHED);
        } else if (StringUtils.equalsIgnoreCase(updatedRiskControlMatrix.getStatus(),StatusType.ASSESSED.toString())) {
            String [] role ={"SCA_APPROVER"};
            sendNotificationToApprover(role,SCA_ASSESSED,updatedRiskControlMatrix.getUpdatedAt(),updatedRiskControlMatrix.getUpdatedBy(),moduleName, updatedRiskControlMatrix.getOrganisationID());
//            sendNotificationToUser(role, SCA_ASSESSED);
        }
        return selfCertificationMatrixReqDto;
    }

    @Override
    public SelfCertificationResponseDto fetchSelfCertificationByID(int selfCertificationMatrixID) throws ComplisutraException {

        SelfCertificationResponseDto dto = new SelfCertificationResponseDto();
        SelfCertificationMatrix updatedRiskControlMatrix = selfCertificationRepository.findById(selfCertificationMatrixID)
                .orElseThrow(() -> new ResourceNotFoundException("craID", "craID", selfCertificationMatrixID + ""));
        ClazzAssembler.entityToDtoMapping(updatedRiskControlMatrix, dto);


        List<Object []> riskList = selfCertificationMatrixRiskRepository.findRiskBySelfCertificationMatrixId(selfCertificationMatrixID);
        List<SelfCertificationRiskDto> riskDtos = riskList.stream()
                .map(risk->{
                    SelfCertificationRiskDto riskControlMatrixRiskDto = new SelfCertificationRiskDto();
                    riskControlMatrixRiskDto.setSelfCertificationMatrixRiskID(ComplisutraUtil.optInt.apply(risk[0]));
                    riskControlMatrixRiskDto.setRiskID(ComplisutraUtil.optInt.apply(risk[1]));
                    riskControlMatrixRiskDto.setCircularID(ComplisutraUtil.optInt.apply(risk[2]));
                    riskControlMatrixRiskDto.setSelfCertificationMatrixID(ComplisutraUtil.optInt.apply(risk[3]));
                    riskControlMatrixRiskDto.setBreachID(ComplisutraUtil.optInt.apply(risk[4]));
                    riskControlMatrixRiskDto.setSelfCertificationRating(ComplisutraUtil.optString.apply(risk[5]));
                    riskControlMatrixRiskDto.setRiskNumber(ComplisutraUtil.optString.apply(risk[6]));
                    riskControlMatrixRiskDto.setRiskDescription(ComplisutraUtil.optString.apply(risk[7]));
                    riskControlMatrixRiskDto.setRiskOwner(ComplisutraUtil.optString.apply(risk[8]));

                    List<Object[]> controls = selfCertificationMatrixRiskRepository.findControlByRiskID(ComplisutraUtil.optInt.apply(risk[9]), ComplisutraUtil.optInt.apply(risk[2]));
                    List<SelfCertificationControlDto> controlDtos = controls.stream()
                            .map(control -> {
                                SelfCertificationControlDto controlDto = new SelfCertificationControlDto();
                                controlDto.setControlID(ComplisutraUtil.optInt.apply(control[0]));
                                controlDto.setControlDescription(ComplisutraUtil.optString.apply(control[1]));
                                controlDto.setControlOwner(ComplisutraUtil.optString.apply(control[2]));
                                controlDto.setControlNumber(ComplisutraUtil.optString.apply(control[3]));
                                return controlDto;
                            })
                            .collect(Collectors.toList());
                    riskControlMatrixRiskDto.setControls(controlDtos);
                    return riskControlMatrixRiskDto;
                })
                .collect(Collectors.toList());
        dto.setRisks(riskDtos);
        return dto;
    }


    @Override
    public SCStatusRespDto fetchAllSelfCertification(Integer pageNo, Integer pageSize, String[] status, String scaSerialNo, Integer organisationID, Integer departmentID, String startDate, String endDate) throws ComplisutraException {
        SCStatusRespDto rcsaStatusResponse = new SCStatusRespDto();
        Pageable pageable = null;
        if (pageSize != null && pageSize.intValue() > 0) {
            pageable = PageRequest.of(pageNo, pageSize);
        }
        String startDateStr = StringUtils.isNoneBlank(startDate) ? startDate + " 00:00:00" : null;
        String endDateStr = StringUtils.isNoneBlank(endDate) ? endDate+" 23:59:59" : null;

        for (String s : status) {

            Page<Object[]> scList = selfCertificationRepository.findAllSelfCertification(new String[]{s},scaSerialNo,organisationID,departmentID,  startDateStr,  endDateStr,pageable);

            List<SelfCertificationResponseDto> rcsaResponseDtos = getSelfCertificationResponse(scList);

            if (StringUtils.equals(s, StatusType.PUBLISHED.toString())) {
                rcsaStatusResponse.setPublishedSC(getPaginationObject(scList, rcsaResponseDtos));
            } else if (StringUtils.equals(s, StatusType.ASSESSED.toString())) {
                rcsaStatusResponse.setAssessedSC(getPaginationObject(scList, rcsaResponseDtos));
            }else if (StringUtils.equals(s, StatusType.APPROVED.toString())) {
                rcsaStatusResponse.setApprovedSC(getPaginationObject(scList, rcsaResponseDtos));
            }
        }

        return rcsaStatusResponse;
    }


    private PaginationResponse getPaginationObject(Page<Object[]> processList, List<SelfCertificationResponseDto> rcsaResponseDtos) {
        PaginationResponse<List<SelfCertificationResponseDto>> paginationResponse = new PaginationResponse<>();
        paginationResponse.setPageNo(processList.getNumber());
        paginationResponse.setPageSize(processList.getSize());
        paginationResponse.setTotalPages(processList.getTotalPages());
        paginationResponse.setTotalRecords(processList.getTotalElements());
        paginationResponse.setData(rcsaResponseDtos);
        return paginationResponse;
    }


    private List<SelfCertificationResponseDto> getSelfCertificationResponse(Page<Object[]> scList) {
        List<SelfCertificationResponseDto> riskControlMatrixRiskDtos =  scList.stream().map(rcsaResponse -> {
            SelfCertificationResponseDto controlMatrixRiskDto = new SelfCertificationResponseDto();
            controlMatrixRiskDto.setSelfCertificationMatrixID(ComplisutraUtil.optInt.apply(rcsaResponse[0]));
            controlMatrixRiskDto.setOrganisationID(ComplisutraUtil.optInt.apply(rcsaResponse[1]));
            controlMatrixRiskDto.setCircularID(ComplisutraUtil.optInt.apply(rcsaResponse[2]));
            controlMatrixRiskDto.setThemeID(ComplisutraUtil.optInt.apply(rcsaResponse[3]));
            controlMatrixRiskDto.setGroupCircularID(ComplisutraUtil.optInt.apply(rcsaResponse[4]));
            controlMatrixRiskDto.setDepartmentID(ComplisutraUtil.optInt.apply(rcsaResponse[5]));
            controlMatrixRiskDto.setStatus(ComplisutraUtil.optString.apply(rcsaResponse[6]));
            controlMatrixRiskDto.setAssessmentInitiation(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[7]));
            controlMatrixRiskDto.setAssessmentPerformedOn(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[8]));
            controlMatrixRiskDto.setNotes(ComplisutraUtil.optString.apply(rcsaResponse[9]));
            controlMatrixRiskDto.setScSerialNo(ComplisutraUtil.optString.apply(rcsaResponse[10]));
            controlMatrixRiskDto.setOrganisationName(ComplisutraUtil.optString.apply(rcsaResponse[11]));
            controlMatrixRiskDto.setDepartmentName(ComplisutraUtil.optString.apply(rcsaResponse[12]));
            controlMatrixRiskDto.setCircularName(ComplisutraUtil.optString.apply(rcsaResponse[13]));
            controlMatrixRiskDto.setRejectionNotes(ComplisutraUtil.optString.apply(rcsaResponse[14]));
            controlMatrixRiskDto.setApproverNotes(ComplisutraUtil.optString.apply(rcsaResponse[15]));
            controlMatrixRiskDto.setThemeName(ComplisutraUtil.optString.apply(rcsaResponse[16]));
            controlMatrixRiskDto.setGroupCircularName(ComplisutraUtil.optString.apply(rcsaResponse[17]));
            controlMatrixRiskDto.setCreatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[18]));
            controlMatrixRiskDto.setCreatedBy(ComplisutraUtil.optString.apply(rcsaResponse[19]));
            controlMatrixRiskDto.setUpdatedBy(ComplisutraUtil.optString.apply(rcsaResponse[20]));
            controlMatrixRiskDto.setUpdatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[21]));
            return controlMatrixRiskDto;
        }).collect(Collectors.toList());
        return riskControlMatrixRiskDtos;
    }

/**
* 
   * @param selfCertificationMatrixID
   * @return
 * @throws ComplisutraException
*/
    @Override
    public boolean inActiveSelfCertification(int selfCertificationMatrixID) throws ComplisutraException {
        SelfCertificationMatrix updatedRiskControlMatrix = selfCertificationRepository.findById(selfCertificationMatrixID)
                .orElseThrow(() -> new ResourceNotFoundException("craID", "craID", selfCertificationMatrixID + ""));

        updatedRiskControlMatrix.setActive(Boolean.FALSE);

        selfCertificationRepository.save(updatedRiskControlMatrix);

        return true;
    }
}