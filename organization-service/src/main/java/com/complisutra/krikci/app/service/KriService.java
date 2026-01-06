package com.complisutra.krikci.app.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.krikci.app.domain.entity.Kri;
import com.complisutra.krikci.app.domain.entity.KriInterpretation;
import com.complisutra.krikci.app.domain.repository.KriInterpretationRepository;
import com.complisutra.krikci.app.domain.repository.KriRepository;
import com.complisutra.krikci.app.service.model.KriDto;
import com.complisutra.krikci.app.service.model.KriInterpretationDto;
import com.complisutra.krikci.app.service.model.KriResponseDto;
import com.complisutra.krikci.app.service.model.KriStatusRespDto;
import com.complisutra.process.app.services.model.StatusType;
import com.complisutra.risk.app.service.model.RiskResponseDto;
import com.complisutra.user.app.domain.entity.UserProfile;
import com.complisutra.user.app.domain.repository.UserProfileRepository;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.complisutra.common.constants.EmailEvents.*;
import static com.complisutra.common.constants.TokenConstant.*;


@Service
public class KriService extends  AbstractApplicationService implements IKriService {
    @Autowired
    private TokenService tokenService;
    @Autowired
    private KriRepository kriRepository;
    @Autowired
    private KriInterpretationRepository kriInterpretationRepository;


    @Autowired
    private UserProfileRepository userProfileRepository;

    private static final Logger LOGGER = LoggerFactory.getLogger(AbstractApplicationService.class);
    private final String moduleName = "KRI";

    @Override
    public KriDto createKri(KriDto kriDto) throws ComplisutraException {
        Kri kri = new Kri();
        if (StringUtils.equals(kriDto.getStatus(), StatusType.PUBLISHED.toString())) {
            String serialNo = tokenService.generateToken(KRI,kriDto.getOrganisationID()).getToken();
            kri.setKriSerialNumber(serialNo);
        }
        ClazzAssembler.dtoToEntityMapping(kriDto, kri);
        kri.setActive(Boolean.TRUE);
        kriRepository.save(kri);
        ClazzAssembler.persistenceObjToDto(kri, kriDto);
        if (!StringUtils.isBlank(kri.getKriSerialNumber())){
            //notification to assesser
            String [] role ={"KRI_ACCEPTOR"};
//            sendNotificationTo(role, RCSA_PUBLISHED,savedMatrix.getCreatedAt());
            sendNotificationToAssesser(role,KRI_ACCEPTED,kri.getCreatedAt(),kri.getCreatedBy(),moduleName,kri.getOrganisationID());
        }
        return kriDto;
    }

    @Override
    public KriDto updateKri(KriDto kriDto) throws ComplisutraException {
          Kri  kri = kriRepository.findById(kriDto.getKriID()).orElseThrow(
                    () -> new ResourceNotFoundException("Kri", "Kri ID", kriDto.getKriID() + "")
          );
        String previousStatus = kri.getStatus();

        if (StringUtils.equals(kriDto.getStatus(), StatusType.PUBLISHED.toString())
                && StringUtils.isBlank(kri.getKriSerialNumber())
        ) {
            String serialNo = tokenService.generateToken(KRI,kriDto.getOrganisationID()).getToken();
            kri.setKriSerialNumber(serialNo);
            kri.setStatus(kriDto.getStatus());
        }
        if (StringUtils.equals(kriDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.PUBLISHED.toString())
        ) {
            kri.setStatus(StatusType.DRAFT.toString());
        } else if (StringUtils.equals(kriDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.ACCEPTED.toString())
        ) {
            kri.setStatus(StatusType.PUBLISHED.toString());
        }else{
            kri.setStatus(kriDto.getStatus());
        }
        ClazzAssembler.dtoToEntityMapping(kriDto, kri);
        kriRepository.save(kri);
        ClazzAssembler.persistenceObjToDto(kri,kriDto);
        if (StringUtils.equalsIgnoreCase(kri.getStatus(),StatusType.PUBLISHED.toString())){
            //notification to assesser
            String [] role ={"KRI_ACCEPTOR"};
            sendNotificationToAssesser(role, KRI_ACCEPTED,kri.getCreatedAt(),kri.getCreatedBy(),moduleName, kriDto.getOrganisationID());

        } else if (StringUtils.equalsIgnoreCase(kri.getStatus(),StatusType.ACCEPTED.toString())) {
            //notification to assesser
            String [] role ={"KRI_APPROVER"};
            sendNotificationToApprover(role, KRI_APPROVED,kri.getUpdatedAt(),kri.getUpdatedBy(),moduleName,kri.getOrganisationID());
        }
        return kriDto;
    }


    @Override
    public KriResponseDto fetchKriById(int kriID) throws ComplisutraException {
        List<Object[]> issue = kriRepository.fetchByKriID(kriID);
        Object[] issues = issue.get(0);
        KriResponseDto kriResponseDto = new KriResponseDto();
        if (issue.size()>0) {
            kriResponseDto.setKriID(ComplisutraUtil.optInt.apply(issues[0]));
            kriResponseDto.setDescription(ComplisutraUtil.optString.apply(issues[1]));
            kriResponseDto.setStatus(ComplisutraUtil.optString.apply(issues[2]));
            kriResponseDto.setKriSerialNo(ComplisutraUtil.optString.apply(issues[3]));
            kriResponseDto.setDepartmentID(ComplisutraUtil.optInt.apply(issues[4]));
            kriResponseDto.setOrganisationID(ComplisutraUtil.optInt.apply(issues[5]));
            kriResponseDto.setRiskID(ComplisutraUtil.optInt.apply(issues[6]));
            kriResponseDto.setOrganisationName(ComplisutraUtil.optString.apply(issues[7]));
            kriResponseDto.setDepartmentName(ComplisutraUtil.optString.apply(issues[8]));
            kriResponseDto.setProcessID(ComplisutraUtil.optInt.apply(issues[9]));
            kriResponseDto.setCircularID(ComplisutraUtil.optInt.apply(issues[10]));
            kriResponseDto.setProcessName(ComplisutraUtil.optString.apply(issues[11]));
            kriResponseDto.setCircularName(ComplisutraUtil.optString.apply(issues[12]));
            kriResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(issues[13]));
            kriResponseDto.setRegulationName(ComplisutraUtil.optString.apply(issues[14]));
            kriResponseDto.setSubProcessID(ComplisutraUtil.optInt.apply(issues[15]));
            kriResponseDto.setRegulationID(ComplisutraUtil.optInt.apply(issues[16]));
            kriResponseDto.setUnit(ComplisutraUtil.optString.apply(issues[17]));
            kriResponseDto.setValue(ComplisutraUtil.optInt.apply(issues[18]));
            kriResponseDto.setCurrency(ComplisutraUtil.optString.apply(issues[19]));
            kriResponseDto.setFrequency(ComplisutraUtil.optString.apply(issues[20]));
            kriResponseDto.setMinValue(ComplisutraUtil.optInt.apply(issues[21]));
            kriResponseDto.setMaxValue(ComplisutraUtil.optInt.apply(issues[22]));
            kriResponseDto.setInnerThreshold(ComplisutraUtil.optInt.apply(issues[23]));
            kriResponseDto.setOuterThreshold(ComplisutraUtil.optInt.apply(issues[24]));
            kriResponseDto.setKriValue(ComplisutraUtil.optInt.apply(issues[25]));
            kriResponseDto.setKriValueIndicator(ComplisutraUtil.optString.apply(issues[26]));
            kriResponseDto.setOwner(ComplisutraUtil.optString.apply(issues[27]));
            kriResponseDto.setExecutionProcess(ComplisutraUtil.optString.apply(issues[28]));
            kriResponseDto.setInterpretation(ComplisutraUtil.optString.apply(issues[29]));
            kriResponseDto.setLegend(ComplisutraUtil.optString.apply(issues[30]));
            kriResponseDto.setTrend(ComplisutraUtil.optString.apply(issues[31]));
            kriResponseDto.setComment(ComplisutraUtil.optString.apply(issues[32]));
            kriResponseDto.setType(ComplisutraUtil.optString.apply(issues[33]));
            kriResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(issues[34]));
            kriResponseDto.setAccepterRejectComment(ComplisutraUtil.optString.apply(issues[35]));
            kriResponseDto.setApproverRejectComment(ComplisutraUtil.optString.apply(issues[36]));
        }
        return kriResponseDto;
    }

    @Override
    public List<RiskResponseDto> findRiskById(int riskID) throws ComplisutraException {
        List<Object[]> list = kriRepository.findProcessAndCircularByRiskID(riskID);
        return list.stream().map(riskLists -> {
            RiskResponseDto riskResponseDto = new RiskResponseDto();
            riskResponseDto.setRiskID(ComplisutraUtil.optInt.apply(riskLists[0]));
            riskResponseDto.setProcessID(ComplisutraUtil.optInt.apply(riskLists[1]));
            riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(riskLists[2]));
            riskResponseDto.setCircularName(ComplisutraUtil.optString.apply(riskLists[3]));
            riskResponseDto.setCircularID(ComplisutraUtil.optInt.apply(riskLists[4]));
            riskResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(riskLists[5]));
            riskResponseDto.setProcessName(ComplisutraUtil.optString.apply(riskLists[6]));
            return riskResponseDto;
        }).collect(Collectors.toList());

    }

    @Override
    public KriInterpretationDto calculateInterpretation(Integer kriValue, String kriValueIndicator) throws ComplisutraException {
        List<KriInterpretation> residualRiskRatings =  kriInterpretationRepository.findAll();
//        String kriInterPretation = "";
        KriInterpretationDto interpretationDto = new KriInterpretationDto();
        interpretationDto.setKriValue(kriValue);
        interpretationDto.setKriValueIndicator(kriValueIndicator);

        for (KriInterpretation interpretation : residualRiskRatings) {
            Integer minScore = interpretation.getThresholdMin();
            Integer maxScore = interpretation.getThresholdMax();
            String minOperator = interpretation.getMinOperator();
            String maxOperator = interpretation.getMaxOperator();
            String expression = "";

            if(minScore == null){
                expression = ComplisutraUtil.buildExpression(kriValue, maxScore, maxOperator);
            }else if(maxScore == null){
                expression = ComplisutraUtil.buildExpression(kriValue, minScore, minOperator);
            }else{
                expression = ComplisutraUtil.buildExpression(kriValue, minScore, minOperator);
                expression += " && ";
                expression += ComplisutraUtil.buildExpression(kriValue, maxScore, maxOperator);
            }

            boolean result = ComplisutraUtil.evaluateExpression.apply(expression);
            if (result) {
                interpretationDto.setInterpretation(interpretation.getInterpretation());
                interpretationDto.setLegend(interpretation.getLegend());
                break;
            }
        }
        KriInterpretation kriInterpretation = kriInterpretationRepository.findTrendByKriValueIndication(kriValueIndicator);
        interpretationDto.setTrend(kriInterpretation.getTrend());

        return interpretationDto;

    }

    @Override
    public KriStatusRespDto fetchAllKri(Integer pageNo, Integer pageSize, String[] status, String kriSerialNo,Integer organisationID, Integer departmentID) throws ComplisutraException {
        KriStatusRespDto kriStatusRespDto = new KriStatusRespDto();
        Pageable pageable = null;
        if (pageSize != null && pageSize.intValue() > 0) {
            pageable = PageRequest.of(pageNo, pageSize);
        }

        for (String s : status) {
            Page<Object[]> kriList = kriRepository.findAllKri(new String[]{s},kriSerialNo,organisationID,departmentID,pageable);
            List<KriResponseDto> kriResponseDtos = getKriResponse(kriList);
            if (StringUtils.equalsIgnoreCase(s, StatusType.DRAFT.toString())) {
                kriStatusRespDto.setDraftKri(getPaginationObject(kriList, kriResponseDtos));
            } else if (StringUtils.equals(s, StatusType.PUBLISHED.toString())) {
                kriStatusRespDto.setPublishedKri(getPaginationObject(kriList, kriResponseDtos));
            } else if (StringUtils.equals(s, StatusType.ACCEPTED.toString())) {
                kriStatusRespDto.setAcceptedKri(getPaginationObject(kriList, kriResponseDtos));
            }else if (StringUtils.equals(s, StatusType.APPROVED.toString())) {
                kriStatusRespDto.setApprovedKri(getPaginationObject(kriList, kriResponseDtos));
            }
        }
        return kriStatusRespDto;
    }

    @Override
    public boolean inActiveKri(int kriID) throws ComplisutraException {
        Kri kri = kriRepository.findById(kriID)
                .orElseThrow(() -> new ResourceNotFoundException("kri", "kriID", kriID + ""));
        kri.setActive(Boolean.FALSE);
        kriRepository.save(kri);
        return true;
    }

    private PaginationResponse getPaginationObject(Page<Object[]> incidentList, List<KriResponseDto> issueResponseDtos) {
    PaginationResponse<List<KriResponseDto>> paginationResponse = new PaginationResponse<>();
    paginationResponse.setPageNo(incidentList.getNumber());
    paginationResponse.setPageSize(incidentList.getSize());
    paginationResponse.setTotalPages(incidentList.getTotalPages());
    paginationResponse.setTotalRecords(incidentList.getTotalElements());
    paginationResponse.setData(issueResponseDtos);
    return paginationResponse;
}

    private List<KriResponseDto> getKriResponse(Page<Object[]> issueList) {
        List<KriResponseDto> riskControlMatrixRiskDtos =  issueList.stream().map(kriResponse -> {
            KriResponseDto kriResponseDto = new KriResponseDto();
            kriResponseDto.setKriID(ComplisutraUtil.optInt.apply(kriResponse[0]));
            kriResponseDto.setDescription(ComplisutraUtil.optString.apply(kriResponse[1]));
            kriResponseDto.setStatus(ComplisutraUtil.optString.apply(kriResponse[2]));
            kriResponseDto.setKriSerialNo(ComplisutraUtil.optString.apply(kriResponse[3]));
            kriResponseDto.setDepartmentID(ComplisutraUtil.optInt.apply(kriResponse[4]));
            kriResponseDto.setOrganisationID(ComplisutraUtil.optInt.apply(kriResponse[5]));
            kriResponseDto.setRiskID(ComplisutraUtil.optInt.apply(kriResponse[6]));
            kriResponseDto.setOrganisationName(ComplisutraUtil.optString.apply(kriResponse[7]));
            kriResponseDto.setDepartmentName(ComplisutraUtil.optString.apply(kriResponse[8]));
            kriResponseDto.setProcessID(ComplisutraUtil.optInt.apply(kriResponse[9]));
            kriResponseDto.setCircularID(ComplisutraUtil.optInt.apply(kriResponse[10]));
            kriResponseDto.setProcessName(ComplisutraUtil.optString.apply(kriResponse[11]));
            kriResponseDto.setCircularName(ComplisutraUtil.optString.apply(kriResponse[12]));
            kriResponseDto.setUnit(ComplisutraUtil.optString.apply(kriResponse[13]));
            kriResponseDto.setValue(ComplisutraUtil.optInt.apply(kriResponse[14]));
            kriResponseDto.setCurrency(ComplisutraUtil.optString.apply(kriResponse[15]));
            kriResponseDto.setFrequency(ComplisutraUtil.optString.apply(kriResponse[16]));
            kriResponseDto.setMinValue(ComplisutraUtil.optInt.apply(kriResponse[17]));
            kriResponseDto.setMaxValue(ComplisutraUtil.optInt.apply(kriResponse[18]));
            kriResponseDto.setInnerThreshold(ComplisutraUtil.optInt.apply(kriResponse[19]));
            kriResponseDto.setOuterThreshold(ComplisutraUtil.optInt.apply(kriResponse[20]));
            kriResponseDto.setKriValue(ComplisutraUtil.optInt.apply(kriResponse[21]));
            kriResponseDto.setKriValueIndicator(ComplisutraUtil.optString.apply(kriResponse[22]));
            kriResponseDto.setExecutionProcess(ComplisutraUtil.optString.apply(kriResponse[23]));
            kriResponseDto.setInterpretation(ComplisutraUtil.optString.apply(kriResponse[24]));
            kriResponseDto.setLegend(ComplisutraUtil.optString.apply(kriResponse[25]));
            kriResponseDto.setTrend(ComplisutraUtil.optString.apply(kriResponse[26]));
            kriResponseDto.setComment(ComplisutraUtil.optString.apply(kriResponse[27]));
            kriResponseDto.setOwner(ComplisutraUtil.optString.apply(kriResponse[28]));
            kriResponseDto.setAccepterRejectComment(ComplisutraUtil.optString.apply(kriResponse[29]));
            kriResponseDto.setApproverRejectComment(ComplisutraUtil.optString.apply(kriResponse[30]));
            kriResponseDto.setCreatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(kriResponse[31]));
            kriResponseDto.setCreatedBy(ComplisutraUtil.optString.apply(kriResponse[32]));
            kriResponseDto.setUpdatedBy(ComplisutraUtil.optString.apply(kriResponse[33]));
            kriResponseDto.setUpdatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(kriResponse[34]));
            return kriResponseDto;
        }).collect(Collectors.toList());
        return riskControlMatrixRiskDtos;
    }


    public void cloneAndSaveKri(Kri existingKri, LocalDateTime now) {
        try {
            Kri clonedKri = (Kri) existingKri.clone();
            clonedKri.setKriID(0);
            clonedKri.setStatus(StatusType.DRAFT.toString());
            clonedKri.setCreatedAt(now);
            clonedKri.setCreatedBy(existingKri.getCreatedBy());
            kriRepository.save(clonedKri);
            UserProfile userProfile = getUserProfile(existingKri.getOwner());
            if (userProfile != null) {
                sendSmsEmailNotification(KRI_REMINDER, null, null, "", userProfile.getEmail(), false);
            } else {
                throw new ComplisutraException("User Not found with the given user name and email " + userProfile.getEmail());
            }
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        } catch (ComplisutraException e) {
            throw new RuntimeException(e);
        }
    }

    private UserProfile getUserProfile(String userName) throws ResourceNotFoundException {
        return userProfileRepository.findByUserName(userName).orElseThrow(
                () -> new ResourceNotFoundException("User Profile", "userID", userName + "")
        );
    }
}

