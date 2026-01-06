package com.complisutra.assessment.compliancerisk.app.services;

import com.complisutra.assessment.compliancerisk.app.domain.entity.CRAResult;
import com.complisutra.assessment.compliancerisk.app.domain.entity.ComplianceRiskControlMatrix;
import com.complisutra.assessment.compliancerisk.app.domain.entity.ComplianceRiskControlMatrixControl;
import com.complisutra.assessment.compliancerisk.app.domain.entity.ComplianceRiskControlMatrixRisk;
import com.complisutra.assessment.compliancerisk.app.domain.repository.CRAResultRepository;
import com.complisutra.assessment.compliancerisk.app.domain.repository.ComplianceControlRepository;
import com.complisutra.assessment.compliancerisk.app.domain.repository.ComplianceRiskRepository;
import com.complisutra.assessment.compliancerisk.app.domain.repository.IComplianceRiskControlRepository;
import com.complisutra.assessment.compliancerisk.app.services.model.requestDto.ComplianceControlDto;
import com.complisutra.assessment.compliancerisk.app.services.model.requestDto.ComplianceRiskControlMatrixReqDto;
import com.complisutra.assessment.compliancerisk.app.services.model.requestDto.ComplianceRiskDto;
import com.complisutra.assessment.compliancerisk.app.services.model.responseDto.CRARespDto;
import com.complisutra.assessment.compliancerisk.app.services.model.responseDto.CRAResultResponse;
import com.complisutra.assessment.compliancerisk.app.services.model.responseDto.CRAStatusRespDto;
import com.complisutra.assessment.operationalrisk.app.domain.entity.ResidualRiskRating;
import com.complisutra.assessment.operationalrisk.app.domain.repository.ResidualRiskRatingRepository;
import com.complisutra.assessment.operationalrisk.app.domain.repository.RiskControlMatrixRepository;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.groupcircular.app.service.model.GroupCircularResponseDto;
import com.complisutra.process.app.services.model.StatusType;
import com.complisutra.user.app.domain.entity.UserProfile;
import com.complisutra.user.app.domain.repository.UserProfileRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.complisutra.common.constants.EmailEvents.*;
import static com.complisutra.common.constants.OrganisationType.DEPARTMENT;
import static com.complisutra.common.constants.OrganisationType.ORGANISATION;
import static com.complisutra.common.constants.TokenConstant.*;


@Service
public class ComplianceRiskService extends AbstractApplicationService implements IComplianceRiskService {

    @Autowired
    IComplianceRiskControlRepository complianceRiskControlRepository;

    @Autowired
    ComplianceRiskRepository complianceRiskRepository;

    @Autowired
    ComplianceControlRepository complianceControlRepository;

    @Autowired
    private ResidualRiskRatingRepository residualRiskRatingRepository;

    @Autowired
    private TokenService tokenService;
    private final String DEPARTMENT = "department";
    private final String moduleName = "CRA";


    @Autowired
    private CRAResultRepository craResultRepository;

    @Autowired
    private RiskControlMatrixRepository riskControlMatrixRepository;

    @Override
    public List<GroupCircularResponseDto> fetchCircularByGcAndThemeID(Integer themeID, Integer organisationID) throws ComplisutraException {
        List<Object[]> list = complianceRiskControlRepository.findByThemeIDAndOrganisationID(themeID, organisationID);
        return list.stream().map(riskControlLists -> {
            GroupCircularResponseDto riskResponseDto = new GroupCircularResponseDto();
            riskResponseDto.setGroupCircularID(ComplisutraUtil.optInt.apply(riskControlLists[0]));
            riskResponseDto.setGroupCircularName(ComplisutraUtil.optString.apply(riskControlLists[1]));
            riskResponseDto.setGroupCircularDescription(ComplisutraUtil.optString.apply(riskControlLists[2]));
            riskResponseDto.setThemeID(ComplisutraUtil.optInt.apply(riskControlLists[3]));
            riskResponseDto.setScope(ComplisutraUtil.optString.apply(riskControlLists[4]));
            riskResponseDto.setThemeName(ComplisutraUtil.optString.apply(riskControlLists[5]));
            riskResponseDto.setOrganisationName(ComplisutraUtil.optString.apply(riskControlLists[6]));
            return riskResponseDto;
        }).collect(Collectors.toList());
    }

    @Override
    public ComplianceRiskControlMatrixReqDto fetchByID(Integer organisationID, Integer departmentID, Integer themeID, Integer groupCircularID, Integer circularID) throws ComplisutraException {
        ComplianceRiskControlMatrixReqDto response = new ComplianceRiskControlMatrixReqDto();
        List<Integer> departmentIds = new ArrayList<>();
        List<ComplianceRiskDto> risks = new ArrayList<>();
        if (organisationID != null && organisationID.intValue() > 0 && departmentID == null) {
            departmentIds = riskControlMatrixRepository.findDeptIdsByOrgId(organisationID);
        } else {
            departmentIds.add(departmentID);
        }
        List<Object[]> riskDetails = complianceRiskControlRepository.fetchAllRisks(departmentIds.toArray(new Integer[0]), themeID, groupCircularID, circularID);

        Set<Integer> skipDuplicateRisk = new HashSet<>();
        List<ComplianceRiskDto> finalRisks = risks;
        riskDetails.forEach(riskDetail -> {
            int riskID = ComplisutraUtil.optInt.apply(riskDetail[0]);
            if (!skipDuplicateRisk.contains(riskID)) {
                ComplianceRiskDto riskDto = new ComplianceRiskDto();
                riskDto.setRiskID(riskID);
                riskDto.setLevel1BaselBusinessLine(ComplisutraUtil.optString.apply(riskDetail[1]));
                riskDto.setLevel2BaselBusinessLine(ComplisutraUtil.optString.apply(riskDetail[2]));
                riskDto.setLevel1EventCategory(ComplisutraUtil.optString.apply(riskDetail[3]));
                riskDto.setLevel2EventCategory(ComplisutraUtil.optString.apply(riskDetail[4]));
                riskDto.setRiskDescription(ComplisutraUtil.optString.apply(riskDetail[5]));
                riskDto.setRiskOwner(ComplisutraUtil.optString.apply(riskDetail[6]));
                riskDto.setFrequency(ComplisutraUtil.optString.apply(riskDetail[7]));
                riskDto.setRiskNumber(ComplisutraUtil.optString.apply(riskDetail[8]));
                riskDto.setCircularID(ComplisutraUtil.optInt.apply(riskDetail[18]));
                riskDto.setControls(getControlDetails(riskDetails, riskID));
                finalRisks.add(riskDto);
            }
            skipDuplicateRisk.add(riskID);
        });

        response.setRisks(finalRisks);
        return response;
    }



    private List<ComplianceControlDto> getControlDetails(List<Object[]> riskDetails, int riskID) {
        Set<Integer> controls = new HashSet<>();
        List<ComplianceControlDto> controlResponseDtos = riskDetails.stream()
                .filter(riskDetail -> {
                    return riskID == ComplisutraUtil.optInt.apply(riskDetail[0])
                            &&  ComplisutraUtil.optInt.apply(riskDetail[9]) > 0
                            && !controls.contains(ComplisutraUtil.optInt.apply(riskDetail[9]));
                })
                .map(riskDetail -> {
                    ComplianceControlDto controlResponseDto = new ComplianceControlDto();
                    controlResponseDto.setControlID(ComplisutraUtil.optInt.apply(riskDetail[9]));
                    controlResponseDto.setControlDescription(ComplisutraUtil.optString.apply(riskDetail[10]));
                    controlResponseDto.setControlOwner(ComplisutraUtil.optString.apply(riskDetail[11]));
                    controlResponseDto.setControlFrequency(ComplisutraUtil.optString.apply(riskDetail[12]));
                    controlResponseDto.setLevelOfReview(ComplisutraUtil.optString.apply(riskDetail[13]));
                    controlResponseDto.setLevelOfAutomation(ComplisutraUtil.optString.apply(riskDetail[14]));
                    controlResponseDto.setLevelOfDetection(ComplisutraUtil.optString.apply(riskDetail[15]));
                    controlResponseDto.setCosoComponent(ComplisutraUtil.optString.apply(riskDetail[16]));
                    controlResponseDto.setControlNumber(ComplisutraUtil.optString.apply(riskDetail[17]));
                    controls.add(controlResponseDto.getControlID());
                    return controlResponseDto;
                }).collect(Collectors.toList());

        return controlResponseDtos;
}


    @Override
    @Transactional
    public ComplianceRiskControlMatrixReqDto createRiskControlMatrix(ComplianceRiskControlMatrixReqDto complianceRiskControlMatrixReqDto) throws ComplisutraException {
        ComplianceRiskControlMatrix riskControlMatrix = new ComplianceRiskControlMatrix();
        ClazzAssembler.dtoToEntityMapping(complianceRiskControlMatrixReqDto,riskControlMatrix);
        riskControlMatrix.setActive(Boolean.TRUE);
        if (StringUtils.equals(complianceRiskControlMatrixReqDto.getStatus(), StatusType.PUBLISHED.toString())) {
            String serialNo = tokenService.generateToken(CRA,complianceRiskControlMatrixReqDto.getOrganisationID()).getToken();
            riskControlMatrix.setCraSerialNo(serialNo);
        }
        ComplianceRiskControlMatrix savedMatrix = complianceRiskControlRepository.save(riskControlMatrix);
        for (ComplianceRiskDto riskDto : complianceRiskControlMatrixReqDto.getRisks()) {
            ComplianceRiskControlMatrixRisk risk = new ComplianceRiskControlMatrixRisk();
            risk.setComplianceRiskControlMatrixID(savedMatrix.getComplianceRiskControlMatrixID());
            risk.setFrequency(riskDto.getFrequency());

            risk.setChangeInRegulation(riskDto.getChangeInRegulation());
            risk.setChangeInBusiness(riskDto.getChangeInBusiness());
            risk.setChangeInProcess(riskDto.getChangeInProcess());
            risk.setExternalPanelActionByRegulation(riskDto.getExternalPanelActionByRegulation());
            risk.setLevelOfTrainingAndAwareness(riskDto.getLevelOfTrainingAndAwareness());

            risk.setOnBusinessContinuity(riskDto.getOnBusinessContinuity());
            risk.setPenalties(riskDto.getPenalties());
            risk.setLegalAction(riskDto.getChangeInBusiness());
            risk.setReputation(riskDto.getReputation());

            risk.setRiskID(riskDto.getRiskID());
            risk.setCircularID(riskDto.getCircularID());
            ComplianceRiskControlMatrixRisk savedRisk = complianceRiskRepository.save(risk);

            for (ComplianceControlDto controlDto : riskDto.getControls()) {
                ComplianceRiskControlMatrixControl control = new ComplianceRiskControlMatrixControl();
                control.setComplianceRiskControlMatrixRiskID(savedRisk.getComplianceRiskControlMatrixRiskID());
                control.setControlID(controlDto.getControlID());
                control.setControlFrequency(controlDto.getControlFrequency());
                control.setLevelOfAutomation(controlDto.getLevelOfAutomation());
                control.setLevelOfDetection(controlDto.getLevelOfDetection());
                control.setLevelOfReview(controlDto.getLevelOfReview());
                control.setPerformanceOfControl(controlDto.getPerformanceOfControl());
                complianceControlRepository.save(control);
            }
        }
        ClazzAssembler.entityToDtoMapping(savedMatrix,complianceRiskControlMatrixReqDto);
        if (!StringUtils.isBlank(savedMatrix.getCraSerialNo())){
            //notification to assesser
            String [] role ={"CRA_ASSESSER"};
//            sendNotificationToUser(role, CRA_PUBLISHED);
            sendNotificationToAssesser(role,CRA_PUBLISHED,savedMatrix.getCreatedAt(),savedMatrix.getCreatedBy(),moduleName,savedMatrix.getOrganisationID());
        }
        return complianceRiskControlMatrixReqDto;
    }


    @Override
    @Transactional
    public ComplianceRiskControlMatrixReqDto updateRiskControlMatrix(ComplianceRiskControlMatrixReqDto complianceRiskControlMatrixReqDto) throws ComplisutraException {
        ComplianceRiskControlMatrix updatedRiskControlMatrix = complianceRiskControlRepository.findById(complianceRiskControlMatrixReqDto.getComplianceRiskControlMatrixID())
                .orElseThrow(() -> new ResourceNotFoundException("craID", "craID", complianceRiskControlMatrixReqDto.getComplianceRiskControlMatrixID() + ""));
        String previousStatus = updatedRiskControlMatrix.getStatus();
        ClazzAssembler.dtoToEntityMapping(complianceRiskControlMatrixReqDto, updatedRiskControlMatrix);

        if (StringUtils.equals(complianceRiskControlMatrixReqDto.getStatus(), StatusType.PUBLISHED.toString())
                && StringUtils.isBlank(updatedRiskControlMatrix.getCraSerialNo())
        ) {
            String serialNo = tokenService.generateToken(CRA,complianceRiskControlMatrixReqDto.getOrganisationID()).getToken();
            updatedRiskControlMatrix.setCraSerialNo(serialNo);
        }
        if (StringUtils.equals(complianceRiskControlMatrixReqDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.PUBLISHED.toString())
        ) {
            updatedRiskControlMatrix.setStatus(StatusType.DRAFT.toString());
        } else if (StringUtils.equals(complianceRiskControlMatrixReqDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.ASSESSED.toString())
        ) {
            updatedRiskControlMatrix.setStatus(StatusType.PUBLISHED.toString());

        }
        complianceRiskControlRepository.save(updatedRiskControlMatrix);

        List<ComplianceRiskControlMatrixRisk> existingRisks = getRisksForAssessment(complianceRiskControlMatrixReqDto.getComplianceRiskControlMatrixID(), updatedRiskControlMatrix);

        for (ComplianceRiskControlMatrixRisk risks : existingRisks) {
            List<ComplianceRiskControlMatrixControl> existingControls = complianceControlRepository.findByComplianceRiskControlMatrixRiskId(risks.getComplianceRiskControlMatrixRiskID());
            for (ComplianceRiskControlMatrixControl c : existingControls) {
                complianceControlRepository.deleteCRAControlByRiskControlMatrixControlID(c.getComplianceRiskControlMatrixControlID());
            }
            complianceRiskRepository.deleteCRAControlByRiskControlMatrixControlID(risks.getComplianceRiskControlMatrixRiskID());
        }
        // Create new risks and controls based on the DTO
        for (ComplianceRiskDto riskDto : complianceRiskControlMatrixReqDto.getRisks()) {
            ComplianceRiskControlMatrixRisk risk = new ComplianceRiskControlMatrixRisk();
            risk.setComplianceRiskControlMatrixID(updatedRiskControlMatrix.getComplianceRiskControlMatrixID());
            risk.setFrequency(riskDto.getFrequency());

            risk.setChangeInRegulation(riskDto.getChangeInRegulation());
            risk.setChangeInBusiness(riskDto.getChangeInBusiness());
            risk.setChangeInProcess(riskDto.getChangeInProcess());
            risk.setExternalPanelActionByRegulation(riskDto.getExternalPanelActionByRegulation());
            risk.setLevelOfTrainingAndAwareness(riskDto.getLevelOfTrainingAndAwareness());

            risk.setOnBusinessContinuity(riskDto.getOnBusinessContinuity());
            risk.setPenalties(riskDto.getPenalties());
            risk.setLegalAction(riskDto.getChangeInBusiness());
            risk.setReputation(riskDto.getReputation());

            risk.setRiskID(riskDto.getRiskID());
            risk.setCircularID(riskDto.getCircularID());
            ComplianceRiskControlMatrixRisk savedRisk = complianceRiskRepository.save(risk);

            for (ComplianceControlDto controlDto : riskDto.getControls()) {
                ComplianceRiskControlMatrixControl control = new ComplianceRiskControlMatrixControl();
                control.setComplianceRiskControlMatrixRiskID(savedRisk.getComplianceRiskControlMatrixRiskID());
                control.setControlID(controlDto.getControlID());
                control.setControlFrequency(controlDto.getControlFrequency());
                control.setLevelOfAutomation(controlDto.getLevelOfAutomation());
                control.setLevelOfDetection(controlDto.getLevelOfDetection());
                control.setLevelOfReview(controlDto.getLevelOfReview());
                control.setPerformanceOfControl(controlDto.getPerformanceOfControl());
                complianceControlRepository.save(control);
            }
        }
        if (StringUtils.equalsIgnoreCase(updatedRiskControlMatrix.getStatus(),StatusType.PUBLISHED.toString())){
            String [] role ={"CRA_ASSESSER"};
//            sendNotificationToUser(role, CRA_PUBLISHED);
            sendNotificationToAssesser(role,CRA_PUBLISHED,updatedRiskControlMatrix.getCreatedAt(),updatedRiskControlMatrix.getCreatedBy(),moduleName,updatedRiskControlMatrix.getOrganisationID());
        }else if (StringUtils.equalsIgnoreCase(updatedRiskControlMatrix.getStatus(),StatusType.ASSESSED.toString())) {
            String [] role ={"CRA_APPROVER"};
//            sendNotificationToUser(role, CRA_ASSESSED);
            sendNotificationToApprover(role,CRA_ASSESSED,updatedRiskControlMatrix.getUpdatedAt(),updatedRiskControlMatrix.getUpdatedBy(),moduleName,updatedRiskControlMatrix.getOrganisationID());
        }
        return complianceRiskControlMatrixReqDto;
    }

    @Override
    public CRARespDto findComplianceRiskControlMatrixRiskID(int complianceRiskControlMatrixID) throws ComplisutraException {

        List<Object[]> rcsa = complianceRiskControlRepository.getCRADetails(complianceRiskControlMatrixID);
        Object[] riskMatrix = rcsa.get(0);

        CRARespDto dto = new CRARespDto();
        dto.setComplianceRiskControlMatrixID(ComplisutraUtil.optInt.apply(riskMatrix[0]));
        dto.setOrganisationID(ComplisutraUtil.optInt.apply(riskMatrix[1]));
        dto.setDepartmentID(ComplisutraUtil.optInt.apply(riskMatrix[2]));
        dto.setCircularID(ComplisutraUtil.optInt.apply(riskMatrix[3]));
        dto.setThemeID(ComplisutraUtil.optInt.apply(riskMatrix[4]));
        dto.setThemeName(ComplisutraUtil.optString.apply(riskMatrix[5]));
        dto.setGroupCircularName(ComplisutraUtil.optString.apply(riskMatrix[6]));
        dto.setGroupCircularID(ComplisutraUtil.optInt.apply(riskMatrix[7]));
        dto.setCircularName(ComplisutraUtil.optString.apply(riskMatrix[8]));
        dto.setOrganisationName(ComplisutraUtil.optString.apply(riskMatrix[9]));
        dto.setDepartmentName(ComplisutraUtil.optString.apply(riskMatrix[10]));
        dto.setNotes(ComplisutraUtil.optString.apply(riskMatrix[11]));
        dto.setStatus(ComplisutraUtil.optString.apply(riskMatrix[12]));
        dto.setAttachmentPath(ComplisutraUtil.optString.apply(riskMatrix[13]));
        dto.setAssessmentStartYear(ComplisutraUtil.optLocalDateTimeSec.apply(riskMatrix[14]));
        dto.setAssessmentEndYear(ComplisutraUtil.optLocalDateTimeSec.apply(riskMatrix[15]));
        dto.setCraSerialNo(ComplisutraUtil.optString.apply(riskMatrix[16]));
        dto.setTimeline(ComplisutraUtil.optLocalDateTimeSec.apply(riskMatrix[17]));
        dto.setRejectionNotes(ComplisutraUtil.optString.apply(riskMatrix[18]));
        dto.setApproverNotes(ComplisutraUtil.optString.apply(riskMatrix[19]));

        List<Object []> riskList = complianceRiskRepository.findRiskByRiskControlMatrixId(complianceRiskControlMatrixID);
        List<ComplianceRiskDto> riskDtos = riskList.stream()
                .map(risk->{
                    ComplianceRiskDto riskControlMatrixRiskDto = new ComplianceRiskDto();
                    riskControlMatrixRiskDto.setComplianceRiskControlMatrixRiskID(ComplisutraUtil.optInt.apply(risk[0]));
                    riskControlMatrixRiskDto.setRiskID(ComplisutraUtil.optInt.apply(risk[1]));

                    riskControlMatrixRiskDto.setOnBusinessContinuity(ComplisutraUtil.optInt.apply(risk[2]));
                    riskControlMatrixRiskDto.setPenalties(ComplisutraUtil.optInt.apply(risk[3]));
                    riskControlMatrixRiskDto.setLegalAction(ComplisutraUtil.optInt.apply(risk[4]));
                    riskControlMatrixRiskDto.setReputation(ComplisutraUtil.optInt.apply(risk[5]));

                    riskControlMatrixRiskDto.setChangeInRegulation(ComplisutraUtil.optInt.apply(risk[6]));
                    riskControlMatrixRiskDto.setChangeInBusiness(ComplisutraUtil.optInt.apply(risk[7]));
                    riskControlMatrixRiskDto.setChangeInProcess(ComplisutraUtil.optInt.apply(risk[8]));
                    riskControlMatrixRiskDto.setExternalPanelActionByRegulation(ComplisutraUtil.optInt.apply(risk[9]));
                    riskControlMatrixRiskDto.setLevelOfTrainingAndAwareness(ComplisutraUtil.optInt.apply(risk[10]));


                    riskControlMatrixRiskDto.setFrequency(ComplisutraUtil.optString.apply(risk[11]));
                    riskControlMatrixRiskDto.setComplianceRiskControlMatrixID(ComplisutraUtil.optInt.apply(risk[12]));
                    riskControlMatrixRiskDto.setRiskOwner(ComplisutraUtil.optString.apply(risk[13]));
                    riskControlMatrixRiskDto.setRiskNumber(ComplisutraUtil.optString.apply(risk[14]));
                    riskControlMatrixRiskDto.setRiskDescription(ComplisutraUtil.optString.apply(risk[15]));
                    riskControlMatrixRiskDto.setCircularID(ComplisutraUtil.optInt.apply(risk[16]));
                    riskControlMatrixRiskDto.setNotes(ComplisutraUtil.optString.apply(risk[17]));

                    List<Object[]> controls = complianceControlRepository.findControlByRiskControlMatrixRiskId(ComplisutraUtil.optInt.apply(risk[0]));
                    List<ComplianceControlDto> controlDtos = controls.stream()
                            .map(control -> {
                                ComplianceControlDto controlDto = new ComplianceControlDto();
                                controlDto.setComplianceRiskControlMatrixControlID(ComplisutraUtil.optInt.apply(control[0]));
                                controlDto.setControlID(ComplisutraUtil.optInt.apply(control[1]));
                                controlDto.setLevelOfAutomation(ComplisutraUtil.optString.apply(control[2]));
                                controlDto.setLevelOfReview(ComplisutraUtil.optString.apply(control[3]));
                                controlDto.setControlFrequency(ComplisutraUtil.optString.apply(control[4]));
                                controlDto.setLevelOfDetection(ComplisutraUtil.optString.apply(control[5]));
                                controlDto.setPerformanceOfControl(ComplisutraUtil.optInt.apply(control[6]));
                                controlDto.setComplianceRiskControlMatrixRiskID(ComplisutraUtil.optInt.apply(control[7]));
                                controlDto.setControlDescription(ComplisutraUtil.optString.apply(control[8]));
                                controlDto.setControlOwner(ComplisutraUtil.optString.apply(control[9]));
                                controlDto.setControlNumber(ComplisutraUtil.optString.apply(control[10]));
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

    private List<ComplianceRiskControlMatrixRisk> getRisksForAssessment(int riskControlMatrixRiskID, ComplianceRiskControlMatrix riskControlMatrix) {
        List<Integer> departmentIds = new ArrayList<>();
        List<Object[]> arr = null;
        if (riskControlMatrix.getOrganisationID() !=0 && riskControlMatrix.getOrganisationID() >0 && riskControlMatrix.getDepartmentID()==0) {
            departmentIds = riskControlMatrixRepository.findDeptIdsByOrgId(riskControlMatrix.getOrganisationID());
            arr= complianceRiskRepository.findByComplianceRiskControlMatrixId(riskControlMatrixRiskID, riskControlMatrix.getCircularID(),departmentIds.toArray(new Integer[0]));
        }else {
            Integer singleId = riskControlMatrix.getDepartmentID();
            arr= complianceRiskRepository.findByComplianceRiskControlMatrixId(riskControlMatrixRiskID, riskControlMatrix.getCircularID(),new Integer[]{singleId});
        }
        return arr.stream().map(objects -> {
            ComplianceRiskControlMatrixRisk riskControlMatrixRisk = new ComplianceRiskControlMatrixRisk();
            riskControlMatrixRisk.setComplianceRiskControlMatrixRiskID(ComplisutraUtil.optInt.apply(objects[0]));
            riskControlMatrixRisk.setRiskID(ComplisutraUtil.optInt.apply(objects[1]));
            riskControlMatrixRisk.setCircularID(ComplisutraUtil.optInt.apply(objects[2]));

            riskControlMatrixRisk.setOnBusinessContinuity(ComplisutraUtil.optInt.apply(objects[3]));
            riskControlMatrixRisk.setPenalties(ComplisutraUtil.optInt.apply(objects[4]));
            riskControlMatrixRisk.setLegalAction(ComplisutraUtil.optInt.apply(objects[5]));
            riskControlMatrixRisk.setReputation(ComplisutraUtil.optInt.apply(objects[6]));

            riskControlMatrixRisk.setChangeInRegulation(ComplisutraUtil.optInt.apply(objects[7]));
            riskControlMatrixRisk.setChangeInBusiness(ComplisutraUtil.optInt.apply(objects[8]));
            riskControlMatrixRisk.setChangeInProcess(ComplisutraUtil.optInt.apply(objects[9]));
            riskControlMatrixRisk.setExternalPanelActionByRegulation(ComplisutraUtil.optInt.apply(objects[10]));
            riskControlMatrixRisk.setLevelOfTrainingAndAwareness(ComplisutraUtil.optInt.apply(objects[11]));

            riskControlMatrixRisk.setFrequency(ComplisutraUtil.optString.apply(objects[12]));
            riskControlMatrixRisk.setComplianceRiskControlMatrixID(ComplisutraUtil.optInt.apply(objects[13]));
            riskControlMatrixRisk.setResidualRisk(ComplisutraUtil.optBigDec.apply(objects[14]));
            riskControlMatrixRisk.setResidualRiskInterpretation(ComplisutraUtil.optString.apply(objects[15]));
            riskControlMatrixRisk.setOrganisationID(ComplisutraUtil.optInt.apply(objects[16]));
            riskControlMatrixRisk.setDepartmentID(ComplisutraUtil.optInt.apply(objects[17]));
            return riskControlMatrixRisk;
        }).collect(Collectors.toList());
    }

    @Override
    public CRAStatusRespDto findAllRcsa(Integer pageNo, Integer pageSize, String[] status, String craSerialNo, Integer organisationID, Integer departmentID, String startDate, String endDate) throws ComplisutraException {
        CRAStatusRespDto rcsaStatusResponse = new CRAStatusRespDto();
        Pageable pageable = null;
        if (pageSize != null && pageSize.intValue() > 0) {
            pageable = PageRequest.of(pageNo, pageSize);
        }
        String startDateStr = startDate + " 00:00:00";
        String endDateStr = endDate+" 23:59:59";

        boolean draftAndPublishedOnly = Arrays.asList(status).contains(StatusType.DRAFT.toString()) && Arrays.asList(status).contains(StatusType.PUBLISHED.toString())  ;

        for (String s : status) {

            Page<Object[]> rcsaList = complianceRiskControlRepository.findAllRcsa(new String[]{s},craSerialNo,organisationID,departmentID,  startDateStr,  endDateStr,pageable);

            List<CRARespDto> rcsaResponseDtos = getRCSAResponse(rcsaList);

            if (StringUtils.equalsIgnoreCase(s, StatusType.DRAFT.toString())) {
                rcsaStatusResponse.setDraftCRA(getPaginationObject(rcsaList, rcsaResponseDtos));
            } else if (StringUtils.equals(s, StatusType.PUBLISHED.toString())) {
                rcsaStatusResponse.setPublishedCRA(getPaginationObject(rcsaList, rcsaResponseDtos));
            } else if (StringUtils.equals(s, StatusType.ASSESSED.toString())) {
                rcsaStatusResponse.setAssessedCRA(getPaginationObject(rcsaList, rcsaResponseDtos));
            }else if (StringUtils.equals(s, StatusType.APPROVED.toString())) {
                rcsaStatusResponse.setApprovedCRA(getPaginationObject(rcsaList, rcsaResponseDtos));
            }

            if(draftAndPublishedOnly && rcsaStatusResponse.getSumOfDraftAndPublished() == null){
                rcsaList = complianceRiskControlRepository.findAllRcsa(new String[]{StatusType.DRAFT.toString(), StatusType.PUBLISHED.toString()}, craSerialNo, organisationID, departmentID, startDateStr, endDateStr, pageable);
                rcsaResponseDtos = getRCSAResponse(rcsaList);
                rcsaStatusResponse.setSumOfDraftAndPublished(getPaginationObject(rcsaList, rcsaResponseDtos));
            }
        }

        return rcsaStatusResponse;
    }


    private PaginationResponse getPaginationObject(Page<Object[]> processList, List<CRARespDto> rcsaResponseDtos) {
        PaginationResponse<List<CRARespDto>> paginationResponse = new PaginationResponse<>();
        paginationResponse.setPageNo(processList.getNumber());
        paginationResponse.setPageSize(processList.getSize());
        paginationResponse.setTotalPages(processList.getTotalPages());
        paginationResponse.setTotalRecords(processList.getTotalElements());
        paginationResponse.setData(rcsaResponseDtos);
        return paginationResponse;
    }


    private List<CRARespDto> getRCSAResponse(Page<Object[]> issueList) {
        List<CRARespDto> riskControlMatrixRiskDtos =  issueList.stream().map(rcsaResponse -> {
            CRARespDto controlMatrixRiskDto = new CRARespDto();
            controlMatrixRiskDto.setComplianceRiskControlMatrixID(ComplisutraUtil.optInt.apply(rcsaResponse[0]));
            controlMatrixRiskDto.setOrganisationID(ComplisutraUtil.optInt.apply(rcsaResponse[1]));
            controlMatrixRiskDto.setCircularID(ComplisutraUtil.optInt.apply(rcsaResponse[2]));
            controlMatrixRiskDto.setThemeID(ComplisutraUtil.optInt.apply(rcsaResponse[3]));
            controlMatrixRiskDto.setGroupCircularID(ComplisutraUtil.optInt.apply(rcsaResponse[4]));
            controlMatrixRiskDto.setAttachmentPath(ComplisutraUtil.optString.apply(rcsaResponse[5]));
            controlMatrixRiskDto.setTimeline(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[6]));
            controlMatrixRiskDto.setDepartmentID(ComplisutraUtil.optInt.apply(rcsaResponse[7]));
            controlMatrixRiskDto.setStatus(ComplisutraUtil.optString.apply(rcsaResponse[8]));
            controlMatrixRiskDto.setAssessmentInitiation(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[9]));
            controlMatrixRiskDto.setAssessmentPerformedOn(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[10]));
            controlMatrixRiskDto.setNotes(ComplisutraUtil.optString.apply(rcsaResponse[11]));
            controlMatrixRiskDto.setCraSerialNo(ComplisutraUtil.optString.apply(rcsaResponse[12]));
            controlMatrixRiskDto.setOrganisationName(ComplisutraUtil.optString.apply(rcsaResponse[13]));
            controlMatrixRiskDto.setDepartmentName(ComplisutraUtil.optString.apply(rcsaResponse[14]));
            controlMatrixRiskDto.setCircularName(ComplisutraUtil.optString.apply(rcsaResponse[15]));
            controlMatrixRiskDto.setRejectionNotes(ComplisutraUtil.optString.apply(rcsaResponse[16]));
            controlMatrixRiskDto.setApproverNotes(ComplisutraUtil.optString.apply(rcsaResponse[17]));
            controlMatrixRiskDto.setThemeName(ComplisutraUtil.optString.apply(rcsaResponse[18]));
            controlMatrixRiskDto.setGroupCircularName(ComplisutraUtil.optString.apply(rcsaResponse[19]));
            controlMatrixRiskDto.setCreatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[20]));
            controlMatrixRiskDto.setCreatedBy(ComplisutraUtil.optString.apply(rcsaResponse[21]));
            controlMatrixRiskDto.setUpdatedBy(ComplisutraUtil.optString.apply(rcsaResponse[22]));
            controlMatrixRiskDto.setUpdatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[23]));

            return controlMatrixRiskDto;
        }).collect(Collectors.toList());
        return riskControlMatrixRiskDtos;
    }

    @Override
    @Transactional
    public String performCRA(Integer complianceRiskControlMatrixID) throws ComplisutraException {

        craResultRepository.softDeleteById(complianceRiskControlMatrixID);

        ComplianceRiskControlMatrix riskControlMatrix = complianceRiskControlRepository.findById(complianceRiskControlMatrixID)
                .orElseThrow(() -> new ResourceNotFoundException("complianceRiskControlMatrix", "complianceRiskControlMatrixID", complianceRiskControlMatrixID + ""));
//        List<Integer> departmentIds = new ArrayList<>();
//
//        if (riskControlMatrix.getOrganisationID() !=0 && riskControlMatrix.getOrganisationID() >0 && riskControlMatrix.getDepartmentID()==0) {
//            departmentIds = riskControlMatrixRepository.findDeptIdsByOrgId(riskControlMatrix.getOrganisationID());
//        }

        List<ComplianceRiskControlMatrixRisk> risks = getRisksForAssessment(complianceRiskControlMatrixID, riskControlMatrix);

        Map<Integer, List<ComplianceRiskControlMatrixRisk>> circularWiseRisksData = risks.stream().collect(Collectors.groupingBy(ComplianceRiskControlMatrixRisk::getCircularID));

        Map<Integer, List<ComplianceRiskControlMatrixRisk>> circularWiseRisks = new HashMap<>();
        List<ComplianceRiskControlMatrixRisk> risksForAssessment = new ArrayList<>();
        circularWiseRisksData.forEach(
                (k, v) -> {
                    List<ComplianceRiskControlMatrixRisk> temp = new ArrayList<>();
                    Map<String, Integer> riskIDs = new HashMap<>();
                    v.forEach(
                            riskControlMatrixRisk -> {
                                String key = riskControlMatrixRisk.getComplianceRiskControlMatrixRiskID() + "_" + riskControlMatrixRisk.getOrganisationID();
                                if (!riskIDs.containsKey(key)) {
                                    temp.add(riskControlMatrixRisk);
                                }
                                riskIDs.put(key, riskControlMatrixRisk.getComplianceRiskControlMatrixRiskID());
                            });
                    risksForAssessment.addAll(temp);
                    circularWiseRisks.put(k, temp);
                });

        List<ResidualRiskRating> residualRiskRatings = residualRiskRatingRepository.findAll();

        Map<String, ResidualRiskRating> ratings = residualRiskRatings.stream().collect(Collectors.toMap(ResidualRiskRating::getInterpretingResidualRisk, Function.identity(), (x, y) -> y));

        Map<String, Object> overallAssessment = riskLevelAssessment(risksForAssessment, residualRiskRatings, ratings);

        if (isCircularLevelAssessment.test(riskControlMatrix)) {
            persistRCSAResult(
                    complianceRiskControlMatrixID,
                    residualRiskRatings,
                    riskControlMatrix.getCircularID(),
                    new BigDecimal(overallAssessment.get("weightedAvg").toString()),
                    CIRCULAR);
        } else if (isGroupCircularLevelAssessment.test(riskControlMatrix)) {
            persistRCSAResult(
                    complianceRiskControlMatrixID,
                    residualRiskRatings,
                    riskControlMatrix.getGroupCircularID(),
                    new BigDecimal(overallAssessment.get("weightedAvg").toString()),
                    GROUPCIRCULAR);
            assessment(complianceRiskControlMatrixID, circularWiseRisks, residualRiskRatings, ratings, CIRCULAR);
            Map<Integer, Set<Integer>> mapping = new HashMap<>();
            circularWiseRisks.keySet().forEach(circularID -> {
                Set<Integer> t = new HashSet<>();
                t.add(riskControlMatrix.getGroupCircularID());
                mapping.put(circularID, t);
            });
            updateMappingForRCSAResult(complianceRiskControlMatrixID, mapping, CIRCULAR, GROUPCIRCULAR);
        } else if (isThemeLevelAssessment.test(riskControlMatrix)) {

            Map<Integer, List<ComplianceRiskControlMatrixRisk>> groupCircularWiseRisks = getGroupCircularWiseRisks(circularWiseRisks);
            Map<Integer, Set<Integer>> groupCircularMapping = assessment(complianceRiskControlMatrixID, groupCircularWiseRisks, residualRiskRatings, ratings, GROUPCIRCULAR);

            assessment(complianceRiskControlMatrixID, circularWiseRisks, residualRiskRatings, ratings, CIRCULAR);

            updateMappingForRCSAResult(complianceRiskControlMatrixID, groupCircularMapping, CIRCULAR, GROUPCIRCULAR);

            Map<Integer, Set<Integer>> themeMapping = new HashMap<>();
            groupCircularMapping.values().forEach(groupCircularSet -> {
                groupCircularSet.forEach(groupCircularID -> {
                    Set<Integer> themeSet = themeMapping.computeIfAbsent(groupCircularID, k -> new HashSet<>());
                    themeSet.add(riskControlMatrix.getThemeID());
                });
            });

            updateMappingForRCSAResult(complianceRiskControlMatrixID, themeMapping, GROUPCIRCULAR, THEME);

            persistRCSAResult(
                    complianceRiskControlMatrixID,
                    residualRiskRatings,
                    riskControlMatrix.getThemeID(),
                    new BigDecimal(overallAssessment.get("weightedAvg").toString()),
                    THEME);
        } else if (isDepartmentLevelAssessment.test(riskControlMatrix)) {

            Map<Integer, List<ComplianceRiskControlMatrixRisk>> themeWiseRisk = getThemeWiseRisks(circularWiseRisks);

            Map<Integer, Set<Integer>> themeGcMapping = assessment(complianceRiskControlMatrixID, themeWiseRisk, residualRiskRatings, ratings, THEME);

            Map<Integer, List<ComplianceRiskControlMatrixRisk>> groupCircularWise = getGroupCircularWiseRisks(circularWiseRisks);

            Map<Integer, Set<Integer>> groupCircularMapping = assessment(complianceRiskControlMatrixID, groupCircularWise, residualRiskRatings, ratings, GROUPCIRCULAR);

            assessment(complianceRiskControlMatrixID, circularWiseRisks, residualRiskRatings, ratings, CIRCULAR);

            updateMappingForRCSAResult(complianceRiskControlMatrixID, groupCircularMapping, CIRCULAR, GROUPCIRCULAR);


            Map<Integer, Set<Integer>> themeGroupCircularMapping = new HashMap<>();

            themeWiseRisk.forEach((themeID, riskList) -> {
                riskList.forEach(risk -> {
                    Integer circularID = risk.getCircularID();
                    groupCircularWise.forEach((groupCircularID, groupCircularRiskList) -> {
                        if (groupCircularRiskList.stream().anyMatch(groupRisk -> groupRisk.getCircularID().equals(circularID))) {
                            Set<Integer> groupCirculars = themeGroupCircularMapping.getOrDefault(themeID, new HashSet<>());
                            groupCirculars.add(groupCircularID);
                            themeGroupCircularMapping.put(themeID, groupCirculars);
                            Set<Integer> parentThemes = themeGroupCircularMapping.getOrDefault(groupCircularID, new HashSet<>());
                            parentThemes.add(themeID);
                            themeGroupCircularMapping.put(groupCircularID, parentThemes);
                        }
                    });
                });
            });

            updateMappingForRCSAResult(complianceRiskControlMatrixID, themeGroupCircularMapping, GROUPCIRCULAR, THEME);

            Map<Integer, Set<Integer>> themeDeptMapping = new HashMap<>();
            themeWiseRisk.forEach((themeID, riskList) -> {
                Integer departmentID = riskList.get(0).getOrganisationID();
                Set<Integer> departmentSet = themeDeptMapping.get(themeID);
                if (departmentSet == null) {
                    departmentSet = new HashSet<>();
                    themeDeptMapping.put(themeID, departmentSet);
                }
                departmentSet.add(departmentID);
            });
            updateMappingForRCSAResult(complianceRiskControlMatrixID, themeDeptMapping, THEME, DEPARTMENT);

            persistRCSAResult(
                    complianceRiskControlMatrixID,
                    residualRiskRatings,
                    riskControlMatrix.getDepartmentID(),
                    new BigDecimal(overallAssessment.get("weightedAvg").toString()),
                    DEPARTMENT);
        } else if (isOrganisationLevelAssessment.test(riskControlMatrix)) {

            // get all department wise risk
            Map<Integer, List<ComplianceRiskControlMatrixRisk>> departmentWiseRisks = getDepartmentWiseRisks(circularWiseRisks);

            // all department assessments lock on rcsa result table
            Map<Integer, Set<Integer>> deptCircularMapping = assessment(complianceRiskControlMatrixID, departmentWiseRisks, residualRiskRatings, ratings, DEPARTMENT);

            // fetch product from process
            Map<Integer, List<ComplianceRiskControlMatrixRisk>> themeWiseRisks = getThemeWiseRisks(circularWiseRisks);

            Map<Integer, Set<Integer>> circularThemeMapping = assessment(complianceRiskControlMatrixID, themeWiseRisks, residualRiskRatings, ratings, THEME);

            Map<Integer, List<ComplianceRiskControlMatrixRisk>> groupCircularWise = getGroupCircularWiseRisks(circularWiseRisks);

            Map<Integer, Set<Integer>> groupCircularMapping = assessment(complianceRiskControlMatrixID, groupCircularWise, residualRiskRatings, ratings, GROUPCIRCULAR);

            assessment(complianceRiskControlMatrixID, circularWiseRisks, residualRiskRatings, ratings, CIRCULAR);

            updateMappingForRCSAResult(complianceRiskControlMatrixID, groupCircularMapping, CIRCULAR, GROUPCIRCULAR);

            Map<Integer, Set<Integer>> themeDeptMapping = new HashMap<>();
            themeWiseRisks.forEach((themeID, riskList) -> {
                riskList.forEach(risk -> {
                    Integer departmentID = risk.getDepartmentID();
                    Set<Integer> departmentSet = themeDeptMapping.get(themeID);
                    if (departmentSet == null) {
                        departmentSet = new HashSet<>();
                        themeDeptMapping.put(themeID, departmentSet);
                    }
                    departmentSet.add(departmentID);
                });
            });
            updateMappingForRCSAResult(complianceRiskControlMatrixID, themeDeptMapping, THEME, DEPARTMENT);

            Map<Integer, Set<Integer>> themeGroupCircularMapping = new HashMap<>();
            themeWiseRisks.forEach((themeID, riskList) -> {
                riskList.forEach(risk -> {
                    Integer circularID = risk.getCircularID();
                    groupCircularWise.forEach((groupCircularID, groupCircularRiskList) -> {
                        if (groupCircularRiskList.stream().anyMatch(groupRisk -> groupRisk.getCircularID().equals(circularID))) {
                            Set<Integer> groupCirculars = themeGroupCircularMapping.get(groupCircularID);
                            if (groupCirculars == null) {
                                groupCirculars = new HashSet<>();
                                themeGroupCircularMapping.put(groupCircularID, groupCirculars);
                            }
                            groupCirculars.add(themeID);
                        }
                    });
                });
            });
            updateMappingForRCSAResult(complianceRiskControlMatrixID, themeGroupCircularMapping, GROUPCIRCULAR, THEME);

            riskControlMatrix.setOrganisationResidualRisk(overallAssessment.get("weightedAvg").toString());
            riskControlMatrix.setOrganisationResidualRiskInterpretation(overallAssessment.get("interpretation").toString());
            complianceRiskControlRepository.save(riskControlMatrix);
        }
        return null;
    }


    private Map<Integer, List<ComplianceRiskControlMatrixRisk>> getGroupCircularWiseRisks(Map<Integer, List<ComplianceRiskControlMatrixRisk>> circularWiseRisks) {

        List<Object[]> circularIds = complianceRiskControlRepository.getGcFromCircular(circularWiseRisks.keySet().toArray(new Integer[0]));
        Map<Integer, List<Object[]>> data = circularIds.stream().collect(Collectors.groupingBy(objects -> ComplisutraUtil.optInt.apply(objects[1])));
        Map<Integer, List<ComplianceRiskControlMatrixRisk>> groupCircularWiseRisks = new HashMap<>();
        data.forEach((k, v) -> {
            List<ComplianceRiskControlMatrixRisk> temp = new ArrayList<>();
            groupCircularWiseRisks.put(k, temp);
            v.forEach(objects -> {
                groupCircularWiseRisks.get(k).addAll(circularWiseRisks.get(ComplisutraUtil.optInt.apply(objects[0])));
            });

        });
        return groupCircularWiseRisks;
    }

    private Map<Integer, List<ComplianceRiskControlMatrixRisk>> getThemeWiseRisks(Map<Integer, List<ComplianceRiskControlMatrixRisk>> circularWiseRisks) {
        List<Object[]> productIds = complianceRiskControlRepository.getThemeFromCircular(circularWiseRisks.keySet().toArray(new Integer[0]));
        Map<Integer, List<Object[]>> data = productIds.stream().collect(Collectors.groupingBy(objects -> ComplisutraUtil.optInt.apply(objects[1])));
        Map<Integer, List<ComplianceRiskControlMatrixRisk>> productWiseRisks = new HashMap<>();
        data.forEach((k, v) -> {
            List<ComplianceRiskControlMatrixRisk> temp = new ArrayList<>();
            productWiseRisks.put(k, temp);
            v.forEach(objects -> {
                productWiseRisks.get(k).addAll(circularWiseRisks.get(ComplisutraUtil.optInt.apply(objects[0])));
            });

        });
        return productWiseRisks;
    }

    private Map<Integer, List<ComplianceRiskControlMatrixRisk>> getDepartmentWiseRisks(Map<Integer, List<ComplianceRiskControlMatrixRisk>> processWiseRisks) {

        List<Object[]> departmentIds = complianceRiskControlRepository.getDepartmentsFromCircular(processWiseRisks.keySet().toArray(new Integer[0]));
        Map<Integer, List<Object[]>> data = departmentIds.stream().collect(Collectors.groupingBy(objects -> ComplisutraUtil.optInt.apply(objects[1])));
        Map<Integer, List<ComplianceRiskControlMatrixRisk>> departmentWiseRisks = new HashMap<>();
        data.forEach((k, v) -> {
            List<ComplianceRiskControlMatrixRisk> temp = new ArrayList<>();
            departmentWiseRisks.put(k, temp);
            v.forEach(objects -> {
                departmentWiseRisks.get(k).addAll(processWiseRisks.get(ComplisutraUtil.optInt.apply(objects[0])));
            });

        });
        return departmentWiseRisks;
    }

    private Map<Integer, Set<Integer>> assessment(Integer riskControlMatrixID, Map<Integer, List<ComplianceRiskControlMatrixRisk>> riskStores, List<ResidualRiskRating> residualRiskRatings, Map<String, ResidualRiskRating> ratings, String type) {
        Map<Integer, Set<Integer>> additionalData = new HashMap<>();

        riskStores.forEach(
                (k, v) -> {
                    AtomicReference<BigDecimal> weightedSum = new AtomicReference<>(BigDecimal.ZERO);
                    v.forEach(
                            riskControlMatrixRisk -> {
                                BigDecimal residualRisk = riskControlMatrixRisk.getResidualRisk();
                                ResidualRiskRating riskRating =
                                        ratings.get(riskControlMatrixRisk.getResidualRiskInterpretation());
                                BigDecimal calcValue = residualRisk.multiply(riskRating.getWeightsInDecimal());
                                weightedSum.set(weightedSum.get().add(calcValue));

                                if (!additionalData.containsKey(riskControlMatrixRisk.getCircularID())) {
                                    Set<Integer> temp = new HashSet<>();
                                    additionalData.put(riskControlMatrixRisk.getCircularID(), temp);
                                }
                                additionalData.get(riskControlMatrixRisk.getCircularID()).add(k);
                            });

                    BigDecimal weightedAvg =
                            weightedSum.get().divide(new BigDecimal(v.size()), 4, RoundingMode.HALF_UP);
                    BigDecimal weightedAvgPer = weightedAvg.multiply(new BigDecimal(100));
                    persistRCSAResult(riskControlMatrixID, residualRiskRatings, k, weightedAvgPer, type);
                });
        return additionalData;
    }

    private void persistRCSAResult(Integer riskControlMatrixID, List<ResidualRiskRating> residualRiskRatings, Integer referenceID, BigDecimal weightedAvgPer, String type) {
        CRAResult rcsaResult = new CRAResult();
        rcsaResult.setComplianceRiskControlMatrixID(riskControlMatrixID);
        rcsaResult.setType(type);
        rcsaResult.setResidualRisk(weightedAvgPer);
        rcsaResult.setResidualRiskInterpretation(getAggregateRRInterPretation(residualRiskRatings, weightedAvgPer.doubleValue()));
        rcsaResult.setReferenceId(referenceID);
        rcsaResult.setActive(Boolean.TRUE);
        craResultRepository.save(rcsaResult);
    }

    Predicate<ComplianceRiskControlMatrix> isCircularLevelAssessment = riskControlMatrix -> {
        return riskControlMatrix.getCircularID() > 0;
    };

    Predicate<ComplianceRiskControlMatrix> isGroupCircularLevelAssessment = riskControlMatrix -> {
        return riskControlMatrix.getGroupCircularID() > 0
                && riskControlMatrix.getCircularID() == 0;
    };
    Predicate<ComplianceRiskControlMatrix> isThemeLevelAssessment = riskControlMatrix -> {
        return riskControlMatrix.getThemeID() > 0
                && riskControlMatrix.getGroupCircularID() == 0
                && riskControlMatrix.getCircularID() == 0
                && riskControlMatrix.getDepartmentID() > 0
                && riskControlMatrix.getOrganisationID() > 0;

    };

    Predicate<ComplianceRiskControlMatrix> isDepartmentLevelAssessment = riskControlMatrix -> {
        return riskControlMatrix.getDepartmentID() > 0
                && riskControlMatrix.getThemeID() == 0
                && riskControlMatrix.getGroupCircularID() == 0
                && riskControlMatrix.getCircularID() == 0;
    };

    Predicate<ComplianceRiskControlMatrix> isOrganisationLevelAssessment = riskControlMatrix -> {
        return riskControlMatrix.getOrganisationID() > 0 && riskControlMatrix.getDepartmentID() == 0
                && riskControlMatrix.getThemeID() == 0
                && riskControlMatrix.getGroupCircularID() == 0
                && riskControlMatrix.getCircularID() == 0;
    };

    private void updateMappingForRCSAResult(Integer riskControlMatrixID, Map<Integer, Set<Integer>> processProductMapping, String type, String refrenceType) {
        Map<String, List<CRAResult>> typeWiseResult = getCRATypeMap(riskControlMatrixID);
        if (typeWiseResult != null) {
            List<CRAResult> rcsaResults = typeWiseResult.get(type);
            for (CRAResult rcsaResult : rcsaResults) {
                if (processProductMapping != null && processProductMapping.containsKey(rcsaResult.getReferenceId()) && rcsaResult.getParentReferenceId() == null) {
                    Set<Integer> tempData = processProductMapping.get(rcsaResult.getReferenceId());
                    if (tempData.size() == 1) {
                        rcsaResult.setParentReferenceId(tempData.stream().findFirst().get());
                        rcsaResult.setParentRefrenceType(refrenceType);
                        craResultRepository.save(rcsaResult);
                    } else {
                        AtomicBoolean isFirstEntry = new AtomicBoolean(true);
                        tempData.forEach(id -> {
                            try {

                                if (isFirstEntry.get()) {
                                    rcsaResult.setParentReferenceId(id);
                                    rcsaResult.setParentRefrenceType(refrenceType);
                                    craResultRepository.save(rcsaResult);
                                } else {
                                    CRAResult clone = (CRAResult) rcsaResult.clone();
                                    clone.setCraResultID(0);
                                    clone.setParentReferenceId(id);
                                    rcsaResult.setParentRefrenceType(refrenceType);
                                    craResultRepository.save(clone);
                                }
                                isFirstEntry.set(false);
                            } catch (CloneNotSupportedException e) {
                                throw new RuntimeException(e);
                            }
                        }); // it could be product or department id
                    }
                }
            }
        }
    }

    private Map<String, List<CRAResult>> getCRATypeMap(int riskControlMatrixId) {
        List<CRAResult> rcsaResults = craResultRepository.findByComplianceRiskControlMatrixIDAndIsActive(riskControlMatrixId, true);
        Map<String, List<CRAResult>> typeWiseResult = rcsaResults.stream().collect(Collectors.groupingBy(CRAResult::getType));
        return typeWiseResult;
    }

    private Map<String, Object> riskLevelAssessment(List<ComplianceRiskControlMatrixRisk> risks, List<ResidualRiskRating> residualRiskRatings, Map<String, ResidualRiskRating> ratings) {
        Map<String, Object> overallAssessment = new HashMap<>();
        AtomicReference<BigDecimal> weightedSum = new AtomicReference<>(BigDecimal.ZERO);

        for (ComplianceRiskControlMatrixRisk risk : risks) {
            List<BigDecimal> highestImpactValue = new ArrayList<>();
            List<BigDecimal> highestProbabilityValue = new ArrayList<>();

            highestImpactValue.add(BigDecimal.valueOf(risk.getOnBusinessContinuity()));
            highestImpactValue.add(BigDecimal.valueOf(risk.getPenalties()));
            highestImpactValue.add(BigDecimal.valueOf(risk.getLegalAction()));
            highestImpactValue.add(BigDecimal.valueOf(risk.getReputation()));

            Collections.sort(highestImpactValue, Collections.reverseOrder());
            BigDecimal riskSeverity = highestImpactValue.get(0);

            highestProbabilityValue.add(BigDecimal.valueOf(risk.getChangeInRegulation()));
            highestProbabilityValue.add(BigDecimal.valueOf(risk.getChangeInBusiness()));
            highestProbabilityValue.add(BigDecimal.valueOf(risk.getChangeInProcess()));
            highestProbabilityValue.add(BigDecimal.valueOf(risk.getExternalPanelActionByRegulation()));
            highestProbabilityValue .add(BigDecimal.valueOf(risk.getLevelOfTrainingAndAwareness()));
            Collections.sort(highestProbabilityValue, Collections.reverseOrder());

            BigDecimal riskProbability = highestProbabilityValue.get(0);

            BigDecimal inherentRisk = riskSeverity.multiply(riskProbability);

            List<ComplianceRiskControlMatrixControl> controls = complianceControlRepository.findByRiskControlMatrixRiskId(risk.getComplianceRiskControlMatrixRiskID());

            BigDecimal controlEffectiveness = BigDecimal.ONE;
            List<BigDecimal> highestControlValue = new ArrayList<>();

            for (ComplianceRiskControlMatrixControl control : controls) {
                BigDecimal preventiveDetectiveCorrective = new BigDecimal(control.getLevelOfDetection());
                BigDecimal makerCheckerReview = new BigDecimal(control.getLevelOfReview());
                BigDecimal manual = new BigDecimal(control.getLevelOfAutomation());
                BigDecimal performanceControl = new BigDecimal(control.getPerformanceOfControl().toString());
                controlEffectiveness =
                        (preventiveDetectiveCorrective.multiply(makerCheckerReview).multiply(manual))
                                .multiply(performanceControl);
                highestControlValue.add(controlEffectiveness);
            }
            Collections.sort(highestControlValue, Collections.reverseOrder());
            BigDecimal residualRisk = BigDecimal.ZERO;
            String residualRiskInterPretation = "";
            if (highestControlValue.size() > 0) {
                residualRisk = inherentRisk.divide(highestControlValue.get(0), 4, RoundingMode.HALF_UP);
                residualRiskInterPretation = getResidualRiskInterPretation(residualRiskRatings, residualRisk.doubleValue());
            } else {
                residualRisk = inherentRisk;
                residualRiskInterPretation = "No control";
            }

            risk.setResidualRiskInterpretation(residualRiskInterPretation);
            risk.setResidualRisk(residualRisk);

            ResidualRiskRating riskRating =
                    ratings.get(residualRiskInterPretation);
            BigDecimal calcValue = residualRisk.multiply(riskRating.getWeightsInDecimal());
            weightedSum.set(weightedSum.get().add(calcValue));
            complianceRiskRepository.save(risk);
        }
        BigDecimal weightedAvg =
                weightedSum.get().divide(new BigDecimal(risks.size()), 4, RoundingMode.HALF_UP);
        BigDecimal weightedAvgPer = weightedAvg.multiply(new BigDecimal(100));
        overallAssessment.put("weightedAvg", weightedAvgPer);
        overallAssessment.put("interpretation", getAggregateRRInterPretation(residualRiskRatings, weightedAvgPer.doubleValue()));
        return overallAssessment;
    }

    private String getAggregateRRInterPretation(List<ResidualRiskRating> residualRiskRatings, double aggregateResidualRisk) {
        String residualRiskInterPretation = "";
        for (ResidualRiskRating residualRiskRating : residualRiskRatings) {
            Integer minScore = residualRiskRating.getAggregateResidualRiskScoreMin();
            Integer maxScore = residualRiskRating.getAggregateResidualRiskScoreMax();
            String minOperator = residualRiskRating.getAggregateResidualRiskScoreMinOperator();
            String maxOperator = residualRiskRating.getAggregateResidualRiskScoreMaxOperator();
            String expression = "";
            if (minScore == null) {
                expression = ComplisutraUtil.buildExpression(aggregateResidualRisk, maxScore, maxOperator);
            } else if (maxScore == null) {
                expression = ComplisutraUtil.buildExpression(aggregateResidualRisk, minScore, minOperator);
            } else {
                expression = ComplisutraUtil.buildExpression(aggregateResidualRisk, minScore, minOperator);
                expression += " && ";
                expression += ComplisutraUtil.buildExpression(aggregateResidualRisk, maxScore, maxOperator);
            }

            boolean result = ComplisutraUtil.evaluateExpression.apply(expression);
            if (result) {
                residualRiskInterPretation = residualRiskRating.getInterpretingResidualRisk();
                break;
            }

        }
        return residualRiskInterPretation;
    }

    private String getResidualRiskInterPretation(List<ResidualRiskRating> residualRiskRatings, double residualRisk) {
        String residualRiskInterPretation = "";
        for (ResidualRiskRating residualRiskRating : residualRiskRatings) {
            int score = residualRiskRating.getScore();
            String operator = residualRiskRating.getScoreOperator();
            String expression = ComplisutraUtil.buildExpression(residualRisk, score, operator);
            boolean result = ComplisutraUtil.evaluateExpression.apply(expression);
            if (result) {
                residualRiskInterPretation = residualRiskRating.getInterpretingResidualRisk();
                break;
            }
        }

        return residualRiskInterPretation;
    }

    @Override
    public boolean inActive(int complianceRiskControlMatrixID) throws ComplisutraException {
        ComplianceRiskControlMatrix riskControlMatrix = complianceRiskControlRepository.findById(complianceRiskControlMatrixID).orElseThrow(
                () -> new ResourceNotFoundException("complianceRiskControlMatrix", "complianceRiskControlMatrixID", complianceRiskControlMatrixID + "")
        );
        riskControlMatrix.setActive(Boolean.FALSE);
        complianceRiskControlRepository.save(riskControlMatrix);
        return true;
    }

    @Override
    public CRAResultResponse getCRAResult(int complianceRiskControlMatrixID) throws ComplisutraException {
        ComplianceRiskControlMatrix riskControlMatrix = complianceRiskControlRepository.findById(complianceRiskControlMatrixID)
                .orElseThrow(() -> new ResourceNotFoundException("riskControlMatrix", "riskControlMatrixID", complianceRiskControlMatrixID + ""));

        Map<String, List<CRAResult>> typeWiseResult = getCRATypeMap(complianceRiskControlMatrixID);
        CRAResultResponse craResultResponse = null;

        if (isCircularLevelAssessment.test(riskControlMatrix)) {
            CRAResult craResult = typeWiseResult.get(CIRCULAR).get(0);
            String circularName = complianceRiskControlRepository.getCircularName(craResult.getReferenceId()).get(0);
            craResultResponse = populateResult(craResult, circularName);
            craResultResponse.setCraResultResponse(getRiskDetailsByCircularID(craResult.getReferenceId(),complianceRiskControlMatrixID));

        } else if (isGroupCircularLevelAssessment.test(riskControlMatrix)) {
            CRAResult groupCircularResult = typeWiseResult.get(GROUPCIRCULAR).get(0);
            String groupCircularName = complianceRiskControlRepository.getGroupCircularName(groupCircularResult.getReferenceId()).get(0);
            craResultResponse = populateResult(groupCircularResult, groupCircularName);
            List<CRAResultResponse> result = new ArrayList<>();

            typeWiseResult.get(CIRCULAR).forEach(craResult -> {
                String circularName = complianceRiskControlRepository.getCircularName(craResult.getReferenceId()).get(0);
                CRAResultResponse temp = populateResult(craResult, circularName);
                temp.setCraResultResponse(getRiskDetailsByCircularID(craResult.getReferenceId(),complianceRiskControlMatrixID));
                result.add(temp);
            });
            craResultResponse.setCraResultResponse(result);
        } else if (isThemeLevelAssessment.test(riskControlMatrix)) {
            CRAResult themeResult = typeWiseResult.get(THEME).get(0);
            String themeName = complianceRiskControlRepository.getThemeName(themeResult.getReferenceId()).get(0);
            craResultResponse = populateResult(themeResult, themeName);
            List<CRAResultResponse> result = new ArrayList<>();

            if (typeWiseResult.get(GROUPCIRCULAR) != null) {
                typeWiseResult.get(GROUPCIRCULAR).forEach(groupCircularResult -> {
                    if (groupCircularResult.getParentReferenceId().equals(themeResult.getReferenceId())) {
                        String groupCircularName = complianceRiskControlRepository.getGroupCircularName(groupCircularResult.getReferenceId()).get(0);
                        CRAResultResponse groupCircularResponse = populateResult(groupCircularResult, groupCircularName);

                        List<CRAResultResponse> circularResults = new ArrayList<>();

                        if (typeWiseResult.get(CIRCULAR) != null) {
                            typeWiseResult.get(CIRCULAR).forEach(circularResult -> {
                                if (circularResult.getParentReferenceId().equals(groupCircularResult.getReferenceId())) {
                                    String circularName = complianceRiskControlRepository.getCircularName(circularResult.getReferenceId()).get(0);
                                    CRAResultResponse circularResponse = populateResult(circularResult, circularName);
                                    circularResponse.setCraResultResponse(getRiskDetailsByCircularID(circularResult.getReferenceId(),complianceRiskControlMatrixID));
                                    circularResults.add(circularResponse);
                                }
                            });
                        }
                        groupCircularResponse.setCraResultResponse(circularResults);
                        result.add(groupCircularResponse);
                    }
                });
            }
            craResultResponse.setCraResultResponse(result);
        } else if (isDepartmentLevelAssessment.test(riskControlMatrix)) {
            ComplianceRiskControlMatrix complianceRiskControlMatrix = complianceRiskControlRepository.findById(complianceRiskControlMatrixID)
                    .orElseThrow(() -> new RuntimeException("Compliance Risk Control Matrix not found"));

            CRAResult departmentResult = typeWiseResult.get(DEPARTMENT).get(0);
            String departmentName = riskControlMatrixRepository.getOrganisationName(departmentResult.getReferenceId(), "Department").get(0);
            craResultResponse = populateResult(departmentResult, departmentName);

            List<CRAResultResponse> themeResults = new ArrayList<>();

            if (typeWiseResult.get(THEME) != null) {
                typeWiseResult.get(THEME).forEach(themeResult -> {
                    String themeName = complianceRiskControlRepository.getThemeName(themeResult.getReferenceId()).get(0);
                    CRAResultResponse themeResponse = populateResult(themeResult, themeName);

                    List<CRAResultResponse> groupCircularResults = new ArrayList<>();

                    if (typeWiseResult.get(GROUPCIRCULAR) != null) {
                        typeWiseResult.get(GROUPCIRCULAR).forEach(groupCircularResult -> {
                            if (groupCircularResult.getParentReferenceId().equals(themeResult.getReferenceId())) {
                                String groupCircularName = complianceRiskControlRepository.getGroupCircularName(groupCircularResult.getReferenceId()).get(0);
                                CRAResultResponse groupCircularResponse = populateResult(groupCircularResult, groupCircularName);

                                List<CRAResultResponse> circularResults = new ArrayList<>();

                                if (typeWiseResult.get(CIRCULAR) != null) {
                                    typeWiseResult.get(CIRCULAR).forEach(obj2 -> {
                                        if (obj2.getParentReferenceId().equals(groupCircularResult.getReferenceId())) {
                                            String circularName = complianceRiskControlRepository.getCircularName(obj2.getReferenceId()).get(0);
                                            CRAResultResponse circularResponse = populateResult(obj2, circularName);
                                            circularResponse.setCraResultResponse(getRiskDetailsByCircularID(obj2.getReferenceId(),complianceRiskControlMatrixID));
                                            circularResults.add(circularResponse);
                                        }
                                    });
                                }

                                groupCircularResponse.setCraResultResponse(circularResults);
                                groupCircularResults.add(groupCircularResponse);
                            }
                        });
                    }

                    themeResponse.setCraResultResponse(groupCircularResults);
                    themeResults.add(themeResponse);
                });
            }

            craResultResponse.setCraResultResponse(themeResults);
        }else if(isOrganisationLevelAssessment.test(riskControlMatrix)){
            String organisationName = riskControlMatrixRepository.getOrganisationName(riskControlMatrix.getOrganisationID(), "Organisation").get(0);
            craResultResponse = CRAResultResponse.builder()
                    .type("organisation")
                    .name(organisationName)
                    .residualRisk(new BigDecimal(riskControlMatrix.getOrganisationResidualRisk()))
                    .interpretation(riskControlMatrix.getOrganisationResidualRiskInterpretation())
                    .build();
            List<CRAResultResponse> departmentResults = new ArrayList<>();

            if (typeWiseResult.get(DEPARTMENT) != null) {
                typeWiseResult.get(DEPARTMENT).forEach(departmentResult -> {
                    String departmentName = riskControlMatrixRepository.getOrganisationName(departmentResult.getReferenceId(), "Department").get(0);
                    CRAResultResponse departmentResponse = populateResult(departmentResult, departmentName);

                    List<CRAResultResponse> themeResults = new ArrayList<>();

                    if (typeWiseResult.get(THEME) != null) {
                        typeWiseResult.get(THEME).forEach(themeResult -> {
                            if (themeResult.getParentReferenceId() != null && themeResult.getParentReferenceId().equals(departmentResult.getReferenceId())) {
                                String themeName = complianceRiskControlRepository.getThemeName(themeResult.getReferenceId()).get(0);
                                CRAResultResponse themeResponse = populateResult(themeResult, themeName);

                                List<CRAResultResponse> groupCircularResults = new ArrayList<>();

                                if (typeWiseResult.get(GROUPCIRCULAR) != null) {
                                    typeWiseResult.get(GROUPCIRCULAR).forEach(groupCircularResult -> {
                                        if (groupCircularResult.getParentReferenceId() != null && groupCircularResult.getParentReferenceId().equals(themeResult.getReferenceId())) {
                                            String groupCircularName = complianceRiskControlRepository.getGroupCircularName(groupCircularResult.getReferenceId()).get(0);
                                            CRAResultResponse groupCircularResponse = populateResult(groupCircularResult, groupCircularName);

                                            List<CRAResultResponse> circularResults = new ArrayList<>();

                                            if (typeWiseResult.get(CIRCULAR) != null) {
                                                typeWiseResult.get(CIRCULAR).forEach(circularResult -> {
                                                    if (circularResult.getParentReferenceId() != null && circularResult.getParentReferenceId().equals(groupCircularResult.getReferenceId())) {
                                                        String circularName = complianceRiskControlRepository.getCircularName(circularResult.getReferenceId()).get(0);
                                                        CRAResultResponse circularResponse = populateResult(circularResult, circularName);
                                                        circularResponse.setCraResultResponse(getRiskDetailsByCircularID(circularResult.getReferenceId(), complianceRiskControlMatrixID));
                                                        circularResults.add(circularResponse);
                                                    }
                                                });
                                            }

                                            groupCircularResponse.setCraResultResponse(circularResults);
                                            groupCircularResults.add(groupCircularResponse);
                                        }
                                    });
                                }
                                themeResponse.setCraResultResponse(groupCircularResults);
                                themeResults.add(themeResponse);
                            }
                        });
                    }

                    departmentResponse.setCraResultResponse(themeResults);
                    departmentResults.add(departmentResponse);
                });
            }

            craResultResponse.setCraResultResponse(departmentResults);
        }
        return craResultResponse;
    }

    private CRAResultResponse populateResult(CRAResult craResult, String name) {
        return CRAResultResponse.builder()
                .type(craResult.getType())
                .residualRisk(craResult.getResidualRisk())
                .interpretation(craResult.getResidualRiskInterpretation())
                .name(name)
                .build();
    }

private List<CRAResultResponse> getRiskDetailsByCircularID(Integer circularID,Integer complianceRiskControlMatrixID) {
    List<Object[]> riskDetails = complianceRiskControlRepository.getRiskDetails(circularID,complianceRiskControlMatrixID);

    return riskDetails.stream().map(objects -> {
        return CRAResultResponse.builder()
                .name(ComplisutraUtil.optString.apply(objects[2]))
                .residualRisk(ComplisutraUtil.optBigDec.apply(objects[4]))
                .interpretation(ComplisutraUtil.optString.apply(objects[5]))
                .type(RISK)
                .build();
    }).collect(Collectors.toList());
}
}