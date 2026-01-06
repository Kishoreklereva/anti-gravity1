package com.complisutra.assessment.operationalrisk.app.services;

import com.complisutra.assessment.operationalrisk.app.domain.entity.*;
import com.complisutra.assessment.operationalrisk.app.domain.repository.*;
import com.complisutra.assessment.operationalrisk.app.services.model.requestDto.RiskControlMatrixControlDto;
import com.complisutra.assessment.operationalrisk.app.services.model.requestDto.RiskControlMatrixReqDto;
import com.complisutra.assessment.operationalrisk.app.services.model.requestDto.RiskControlMatrixRiskDto;
import com.complisutra.assessment.operationalrisk.app.services.model.responseDto.RCSAResultResponse;
import com.complisutra.assessment.operationalrisk.app.services.model.responseDto.RcsaRespDto;
import com.complisutra.assessment.operationalrisk.app.services.model.responseDto.RcsaStatusResponse;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.process.app.services.model.StatusType;
import com.complisutra.process.app.services.model.responseDto.ProcessResponseDto;
import com.complisutra.product.app.services.model.ProductResponseDto;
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
import static com.complisutra.common.constants.TokenConstant.RCSA;

@Service
public class RiskControlAssessmentService extends AbstractApplicationService implements IRiskControlAssessmentService {

    @Autowired
    private RiskControlMatrixRepository riskControlMatrixRepository;

    @Autowired
    private RiskControlMatrixRiskRepository riskControlMatrixRiskRepository;

    @Autowired
    private ResidualRiskRatingRepository residualRiskRatingRepository;

    @Autowired
    private RCSAResultRepository rcsaResultRepository;

    @Autowired
    private RiskControlMatrixControlRepository riskControlMatrixControlRepository;
    @Autowired
    private TokenService tokenService;


    private final String PROCESS = "process";
    private final String PRODUCT = "product";
    private final String DEPARTMENT = "department";
    private final String RISK = "RISK";
    private final String moduleName = "RCSA";

    @Override
    @Transactional
    public RiskControlMatrixReqDto createRiskControlMatrix(RiskControlMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException {
        RiskControlMatrix riskControlMatrix = new RiskControlMatrix();
        ClazzAssembler.dtoToEntityMapping(riskControlMatrixReqDto,riskControlMatrix);
        riskControlMatrix.setActive(Boolean.TRUE);
        if (StringUtils.equals(riskControlMatrixReqDto.getStatus(), StatusType.PUBLISHED.toString())) {
            String serialNo = tokenService.generateToken(RCSA,riskControlMatrixReqDto.getOrganisationID()).getToken();
            riskControlMatrix.setRcsaSerialNo(serialNo);
        }

        RiskControlMatrix savedMatrix = riskControlMatrixRepository.save(riskControlMatrix);
        for (RiskControlMatrixRiskDto riskDto : riskControlMatrixReqDto.getRisks()) {
            RiskControlMatrixRisk risk = new RiskControlMatrixRisk();
            risk.setRiskControlMatrixID(savedMatrix.getRiskControlMatrixID());
            risk.setFrequency(riskDto.getFrequency());
            risk.setRiskProbability(riskDto.getRiskProbability());
            risk.setRiskSeverity(riskDto.getRiskSeverity());
            risk.setRiskID(riskDto.getRiskID());
            risk.setProcessID(riskDto.getProcessID());
            RiskControlMatrixRisk savedRisk = riskControlMatrixRiskRepository.save(risk);

            for (RiskControlMatrixControlDto controlDto : riskDto.getControls()) {
                RiskControlMatrixControl control = new RiskControlMatrixControl();
                control.setRiskControlMatrixRiskID(savedRisk.getRiskControlMatrixRiskID());
                control.setControlID(controlDto.getControlID());
                control.setControlFrequency(controlDto.getControlFrequency());
                control.setLevelOfAutomation(controlDto.getLevelOfAutomation());
                control.setLevelOfDetection(controlDto.getLevelOfDetection());
                control.setLevelOfReview(controlDto.getLevelOfReview());
                control.setPerformanceOfControl(controlDto.getPerformanceOfControl());
                riskControlMatrixControlRepository.save(control);
            }
        }
        ClazzAssembler.entityToDtoMapping(savedMatrix,riskControlMatrixReqDto);
        if (!StringUtils.isBlank(savedMatrix.getRcsaSerialNo())){
            //notification to assesser
            String [] role ={"RCSA_ASSESSER"};
//            sendNotificationTo(role, RCSA_PUBLISHED,savedMatrix.getCreatedAt());
            sendNotificationToAssesser(role, RCSA_PUBLISHED,savedMatrix.getCreatedAt(),savedMatrix.getCreatedBy(),moduleName,savedMatrix.getOrganisationID());
        }
        return riskControlMatrixReqDto;
    }


    @Override
    @Transactional
    public RiskControlMatrixReqDto updateRiskControlMatrix(RiskControlMatrixReqDto riskControlMatrixReqDto) throws ComplisutraException {
        RiskControlMatrix updatedRiskControlMatrix = riskControlMatrixRepository.findById(riskControlMatrixReqDto.getRiskControlMatrixID())
                .orElseThrow(() -> new ResourceNotFoundException("Process", "processID", riskControlMatrixReqDto.getRiskControlMatrixID() + ""));
        String previousStatus = updatedRiskControlMatrix.getStatus();
        ClazzAssembler.dtoToEntityMapping(riskControlMatrixReqDto, updatedRiskControlMatrix);

        if (StringUtils.equals(riskControlMatrixReqDto.getStatus(), StatusType.PUBLISHED.toString())
                && StringUtils.isBlank(updatedRiskControlMatrix.getRcsaSerialNo())
        ) {
            String serialNo = tokenService.generateToken(RCSA,riskControlMatrixReqDto.getOrganisationID()).getToken();
            updatedRiskControlMatrix.setRcsaSerialNo(serialNo);
        }
        if (StringUtils.equals(riskControlMatrixReqDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.PUBLISHED.toString())
        ) {
            updatedRiskControlMatrix.setStatus(StatusType.DRAFT.toString());
        } else if (StringUtils.equals(riskControlMatrixReqDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.ASSESSED.toString())
        ) {
            updatedRiskControlMatrix.setStatus(StatusType.PUBLISHED.toString());
        }
        riskControlMatrixRepository.save(updatedRiskControlMatrix);

        List<RiskControlMatrixRisk> existingRisks = getRisksForAssessment(riskControlMatrixReqDto.getRiskControlMatrixID(), updatedRiskControlMatrix);

        for (RiskControlMatrixRisk risks : existingRisks) {
            List<RiskControlMatrixControl> existingControls = riskControlMatrixControlRepository.findByRiskControlMatrixRiskId(risks.getRiskControlMatrixRiskID());
            for (RiskControlMatrixControl c : existingControls) {
                riskControlMatrixControlRepository.deleteRCSAControlByRiskControlMatrixControlID(c.getRiskControlMatrixControlID());
            }
            riskControlMatrixRiskRepository.deleteRCSAControlByRiskControlMatrixControlID(risks.getRiskControlMatrixRiskID());
        }
            // Create new risks and controls based on the DTO
            for (RiskControlMatrixRiskDto riskDto : riskControlMatrixReqDto.getRisks()) {
                RiskControlMatrixRisk risk = new RiskControlMatrixRisk();
                risk.setRiskControlMatrixID(updatedRiskControlMatrix.getRiskControlMatrixID());
                risk.setFrequency(riskDto.getFrequency());
                risk.setRiskProbability(riskDto.getRiskProbability());
                risk.setRiskSeverity(riskDto.getRiskSeverity());
                risk.setRiskID(riskDto.getRiskID());
                risk.setProcessID(riskDto.getProcessID());
                RiskControlMatrixRisk savedRisk = riskControlMatrixRiskRepository.save(risk);

                for (RiskControlMatrixControlDto controlDto : riskDto.getControls()) {
                    RiskControlMatrixControl control = new RiskControlMatrixControl();
                    control.setRiskControlMatrixRiskID(savedRisk.getRiskControlMatrixRiskID());
                    control.setControlID(controlDto.getControlID());
                    control.setControlFrequency(controlDto.getControlFrequency());
                    control.setLevelOfAutomation(controlDto.getLevelOfAutomation());
                    control.setLevelOfDetection(controlDto.getLevelOfDetection());
                    control.setLevelOfReview(controlDto.getLevelOfReview());
                    control.setPerformanceOfControl(controlDto.getPerformanceOfControl());
                    riskControlMatrixControlRepository.save(control);
                }
            }
        if (StringUtils.equalsIgnoreCase(updatedRiskControlMatrix.getStatus(),StatusType.PUBLISHED.toString())){
            //notification to assesser
            String [] role ={"RCSA_ASSESSER"};
//            sendNotificationToUser(role, RCSA_PUBLISHED);
            sendNotificationToAssesser(role, RCSA_PUBLISHED,updatedRiskControlMatrix.getCreatedAt(),updatedRiskControlMatrix.getCreatedBy(),moduleName, updatedRiskControlMatrix.getOrganisationID());
        } else if (StringUtils.equalsIgnoreCase(updatedRiskControlMatrix.getStatus(),StatusType.ASSESSED.toString())) {
            //notification to assesser
            String [] role ={"RCSA_APPROVER"};
            sendNotificationToApprover(role, RCSA_ASSESSED,updatedRiskControlMatrix.getUpdatedAt(),updatedRiskControlMatrix.getUpdatedBy(),moduleName,updatedRiskControlMatrix.getOrganisationID());
//        } else if (StringUtils.equalsIgnoreCase(riskControlMatrixReqDto.getStatus(),StatusType.REJECTED.toString())) {
//            String [] role ={"RCSA_CREATOR"};
//            sendNotificationToApprover(role, RCSA_ASSESSED,updatedRiskControlMatrix.getUpdatedAt(),updatedRiskControlMatrix.getUpdatedBy(),moduleName);
        }
        return riskControlMatrixReqDto;
    }

    private List<RiskControlMatrixRisk> getRisksForAssessment(int riskControlMatrixRiskID, RiskControlMatrix riskControlMatrix) {

        List<Object[]> arr =   riskControlMatrixRiskRepository.findByRiskControlMatrixId(riskControlMatrixRiskID, riskControlMatrix.getProcessID(), riskControlMatrix.getOrganisationID(), riskControlMatrix.getDepartmentID());

        return arr.stream().map(objects -> {
            RiskControlMatrixRisk riskControlMatrixRisk = new RiskControlMatrixRisk();
            riskControlMatrixRisk.setRiskControlMatrixRiskID(ComplisutraUtil.optInt.apply(objects[0]));
            riskControlMatrixRisk.setRiskID(ComplisutraUtil.optInt.apply(objects[1]));
            riskControlMatrixRisk.setProcessID(ComplisutraUtil.optInt.apply(objects[2]));
            riskControlMatrixRisk.setRiskProbability(ComplisutraUtil.optString.apply(objects[3]));
            riskControlMatrixRisk.setRiskSeverity(ComplisutraUtil.optString.apply(objects[4]));
            riskControlMatrixRisk.setFrequency(ComplisutraUtil.optString.apply(objects[5]));
            riskControlMatrixRisk.setRiskControlMatrixID(ComplisutraUtil.optInt.apply(objects[6]));
            riskControlMatrixRisk.setResidualRisk(ComplisutraUtil.optBigDec.apply(objects[7]));
            riskControlMatrixRisk.setResidualRiskInterpretation(ComplisutraUtil.optString.apply(objects[8]));
            riskControlMatrixRisk.setOrganisationID(ComplisutraUtil.optInt.apply(objects[9]));
            return riskControlMatrixRisk;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ProcessResponseDto> findProcessByProduct(int productID) throws ComplisutraException {
        List<Object[]> getProcessesByProduct = riskControlMatrixRepository.getProcessesByProduct(productID);
        return getProcessesByProduct.stream().map(processList -> {
            ProcessResponseDto processResponseDto = new ProcessResponseDto();
            processResponseDto.setProcessID(ComplisutraUtil.optInt.apply(processList[0]));
            processResponseDto.setProcessSerialNo(ComplisutraUtil.optString.apply(processList[1]));
            processResponseDto.setParentProcessID(ComplisutraUtil.optInt.apply(processList[2]));
            processResponseDto.setProcessName(ComplisutraUtil.optString.apply(processList[3]));
            processResponseDto.setOrganisationID(ComplisutraUtil.optInt.apply(processList[4]));
            return processResponseDto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ProductResponseDto> findDeptByProduct(int productID) throws ComplisutraException {
        List<Object[]> getProcessesByProduct = riskControlMatrixRepository.findProductIdsByDepartmentId(productID);
        return getProcessesByProduct.stream().map(processList -> {
            ProductResponseDto processResponseDto = new ProductResponseDto();
            processResponseDto.setProductID(ComplisutraUtil.optInt.apply(processList[0]));
            processResponseDto.setProductName(ComplisutraUtil.optString.apply(processList[1]));
            return processResponseDto;
        }).collect(Collectors.toList());
    }

    @Override
    public RcsaRespDto findRiskControlMatrixRiskID(int riskControlMatrixID) throws ComplisutraException {

        List<Object[]> rcsa = riskControlMatrixRepository.getRcsaDetails(riskControlMatrixID);
        Object[] riskMatrix = rcsa.get(0);

        RcsaRespDto dto = new RcsaRespDto();
        dto.setRiskControlMatrixID(ComplisutraUtil.optInt.apply(riskMatrix[0]));
        dto.setOrganisationID(ComplisutraUtil.optInt.apply(riskMatrix[1]));
        dto.setDepartmentID(ComplisutraUtil.optInt.apply(riskMatrix[2]));
        dto.setProductName(ComplisutraUtil.optString.apply(riskMatrix[3]));
        dto.setProductID(ComplisutraUtil.optInt.apply(riskMatrix[4]));
        dto.setProcessID(ComplisutraUtil.optInt.apply(riskMatrix[5]));
        dto.setProcessName(ComplisutraUtil.optString.apply(riskMatrix[6]));
        dto.setOrganisationName(ComplisutraUtil.optString.apply(riskMatrix[7]));
        dto.setDepartmentName(ComplisutraUtil.optString.apply(riskMatrix[8]));
        dto.setStatus(ComplisutraUtil.optString.apply(riskMatrix[9]));
        dto.setAttachmentPath(ComplisutraUtil.optString.apply(riskMatrix[10]));
        dto.setAssessmentStartYear(ComplisutraUtil.optLocalDateTimeSec.apply(riskMatrix[11]));
        dto.setAssessmentEndYear(ComplisutraUtil.optLocalDateTimeSec.apply(riskMatrix[12]));
        dto.setNotes(ComplisutraUtil.optString.apply(riskMatrix[13]));
        dto.setRcsaSerialNo(ComplisutraUtil.optString.apply(riskMatrix[14]));
        dto.setTimeline(ComplisutraUtil.optLocalDateTimeSec.apply(riskMatrix[15]));
        dto.setRejectionNotes(ComplisutraUtil.optString.apply(riskMatrix[16]));
        dto.setApproverNotes(ComplisutraUtil.optString.apply(riskMatrix[17]));

        List<Object []> riskList = riskControlMatrixRiskRepository.findRiskByRiskControlMatrixId(riskControlMatrixID);
        List<RiskControlMatrixRiskDto> riskDtos = riskList.stream()
                .map(risk->{
                    RiskControlMatrixRiskDto riskControlMatrixRiskDto = new RiskControlMatrixRiskDto();
                    riskControlMatrixRiskDto.setRiskControlMatrixRiskID(ComplisutraUtil.optInt.apply(risk[0]));
                    riskControlMatrixRiskDto.setRiskID(ComplisutraUtil.optInt.apply(risk[1]));
                    riskControlMatrixRiskDto.setRiskProbability(ComplisutraUtil.optString.apply(risk[2]));
                    riskControlMatrixRiskDto.setRiskSeverity(ComplisutraUtil.optString.apply(risk[3]));
                    riskControlMatrixRiskDto.setFrequency(ComplisutraUtil.optString.apply(risk[4]));
//                    riskControlMatrixRiskDto.setRiskVelocity(ComplisutraUtil.optString.apply(risk[5]));
                    riskControlMatrixRiskDto.setRiskControlMatrixID(ComplisutraUtil.optInt.apply(risk[5]));
                    riskControlMatrixRiskDto.setRiskOwner(ComplisutraUtil.optString.apply(risk[6]));
                    riskControlMatrixRiskDto.setRiskNumber(ComplisutraUtil.optString.apply(risk[7]));
                    riskControlMatrixRiskDto.setRiskDescription(ComplisutraUtil.optString.apply(risk[8]));
                    riskControlMatrixRiskDto.setProcessID(ComplisutraUtil.optInt.apply(risk[9]));
                    riskControlMatrixRiskDto.setNotes(ComplisutraUtil.optString.apply(risk[10]));

                    List<Object[]> controls = riskControlMatrixControlRepository.findControlByRiskControlMatrixRiskId(ComplisutraUtil.optInt.apply(risk[0]));
                    List<RiskControlMatrixControlDto> controlDtos = controls.stream()
                            .map(control -> {
                                RiskControlMatrixControlDto controlDto = new RiskControlMatrixControlDto();
                                controlDto.setRiskControlMatrixControlID(ComplisutraUtil.optInt.apply(control[0]));
                                controlDto.setControlID(ComplisutraUtil.optInt.apply(control[1]));
                                controlDto.setLevelOfAutomation(ComplisutraUtil.optString.apply(control[2]));
                                controlDto.setLevelOfReview(ComplisutraUtil.optString.apply(control[3]));
                                controlDto.setControlFrequency(ComplisutraUtil.optString.apply(control[4]));
                                controlDto.setLevelOfDetection(ComplisutraUtil.optString.apply(control[5]));
                                controlDto.setPerformanceOfControl(ComplisutraUtil.optInt.apply(control[6]));
                                controlDto.setRiskControlMatrixRiskID(ComplisutraUtil.optInt.apply(control[7]));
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

    @Override
    public RcsaStatusResponse findAllRcsa(Integer pageNo, Integer pageSize, String[] status, String rcsaSerialNo, Integer organisationID, Integer departmentID, String startDate, String endDate) throws ComplisutraException {
        RcsaStatusResponse rcsaStatusResponse = new RcsaStatusResponse();
        Pageable pageable = null;
        if (pageSize != null && pageSize.intValue() > 0) {
            pageable = PageRequest.of(pageNo, pageSize);
        }
        String startDateStr = startDate + " 00:00:00";
        String endDateStr = endDate+" 23:59:59";

        boolean draftAndPublishedOnly = Arrays.asList(status).contains(StatusType.DRAFT.toString()) && Arrays.asList(status).contains(StatusType.PUBLISHED.toString())  ;

        for (String s : status) {

            Page<Object[]> rcsaList = riskControlMatrixRepository.findAllRcsa(new String[]{s},rcsaSerialNo,organisationID,departmentID,  startDateStr,  endDateStr,pageable);

            List<RcsaRespDto> rcsaResponseDtos = getRCSAResponse(rcsaList);

            if (StringUtils.equalsIgnoreCase(s, StatusType.DRAFT.toString())) {
                rcsaStatusResponse.setDraftRCSA(getPaginationObject(rcsaList, rcsaResponseDtos));
            } else if (StringUtils.equals(s, StatusType.PUBLISHED.toString())) {
                rcsaStatusResponse.setPublishedRCSA(getPaginationObject(rcsaList, rcsaResponseDtos));
            } else if (StringUtils.equals(s, StatusType.ASSESSED.toString())) {
                rcsaStatusResponse.setAssessedRCSA(getPaginationObject(rcsaList, rcsaResponseDtos));
            }else if (StringUtils.equals(s, StatusType.APPROVED.toString())) {
                rcsaStatusResponse.setApprovedRCSA(getPaginationObject(rcsaList, rcsaResponseDtos));
            }

            if(draftAndPublishedOnly && rcsaStatusResponse.getSumOfDraftAndPublished() == null){
                rcsaList = riskControlMatrixRepository.findAllRcsa(new String[]{StatusType.DRAFT.toString(), StatusType.PUBLISHED.toString()},rcsaSerialNo,organisationID,departmentID ,  startDateStr,  endDateStr,pageable);
                rcsaResponseDtos = getRCSAResponse(rcsaList);
                rcsaStatusResponse.setSumOfDraftAndPublished(getPaginationObject(rcsaList, rcsaResponseDtos));
            }
        }

        return rcsaStatusResponse;
    }

    private PaginationResponse getPaginationObject(Page<Object[]> processList, List<RcsaRespDto> rcsaResponseDtos) {
        PaginationResponse<List<RcsaRespDto>> paginationResponse = new PaginationResponse<>();
        paginationResponse.setPageNo(processList.getNumber());
        paginationResponse.setPageSize(processList.getSize());
        paginationResponse.setTotalPages(processList.getTotalPages());
        paginationResponse.setTotalRecords(processList.getTotalElements());
        paginationResponse.setData(rcsaResponseDtos);
        return paginationResponse;
    }

    private List<RcsaRespDto> getRCSAResponse(Page<Object[]> issueList) {
        List<RcsaRespDto> riskControlMatrixRiskDtos =  issueList.stream().map(rcsaResponse -> {
            RcsaRespDto controlMatrixRiskDto = new RcsaRespDto();
            controlMatrixRiskDto.setRiskControlMatrixID(ComplisutraUtil.optInt.apply(rcsaResponse[0]));
            controlMatrixRiskDto.setOrganisationID(ComplisutraUtil.optInt.apply(rcsaResponse[1]));
            controlMatrixRiskDto.setProductID(ComplisutraUtil.optInt.apply(rcsaResponse[2]));
            controlMatrixRiskDto.setProcessID(ComplisutraUtil.optInt.apply(rcsaResponse[3]));
            controlMatrixRiskDto.setAttachmentPath(ComplisutraUtil.optString.apply(rcsaResponse[4]));
            controlMatrixRiskDto.setTimeline(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[5]));
            controlMatrixRiskDto.setDepartmentID(ComplisutraUtil.optInt.apply(rcsaResponse[6]));
            controlMatrixRiskDto.setStatus(ComplisutraUtil.optString.apply(rcsaResponse[7]));
            controlMatrixRiskDto.setAssessmentInitiation(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[8]));
            controlMatrixRiskDto.setAssessmentPerformedOn(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[9]));
            controlMatrixRiskDto.setNotes(ComplisutraUtil.optString.apply(rcsaResponse[10]));
            controlMatrixRiskDto.setRcsaSerialNo(ComplisutraUtil.optString.apply(rcsaResponse[11]));
            controlMatrixRiskDto.setOrganisationName(ComplisutraUtil.optString.apply(rcsaResponse[12]));
            controlMatrixRiskDto.setDepartmentName(ComplisutraUtil.optString.apply(rcsaResponse[13]));
            controlMatrixRiskDto.setProductName(ComplisutraUtil.optString.apply(rcsaResponse[14]));
            controlMatrixRiskDto.setProcessName(ComplisutraUtil.optString.apply(rcsaResponse[15]));
            controlMatrixRiskDto.setRejectionNotes(ComplisutraUtil.optString.apply(rcsaResponse[16]));
            controlMatrixRiskDto.setApproverNotes(ComplisutraUtil.optString.apply(rcsaResponse[17]));
            controlMatrixRiskDto.setCreatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[18]));
            controlMatrixRiskDto.setCreatedBy(ComplisutraUtil.optString.apply(rcsaResponse[19]));
            controlMatrixRiskDto.setUpdatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(rcsaResponse[20]));
            controlMatrixRiskDto.setUpdatedBy(ComplisutraUtil.optString.apply(rcsaResponse[21]));
            return controlMatrixRiskDto;
        }).collect(Collectors.toList());
        return riskControlMatrixRiskDtos;
    }

    Predicate<RiskControlMatrix> isProcessLevelAssessment = riskControlMatrix -> {
        return riskControlMatrix.getProcessID() > 0;
    };

    Predicate<RiskControlMatrix> isProductLevelAssessment = riskControlMatrix -> {
        return riskControlMatrix.getProductID() > 0
                && riskControlMatrix.getProcessID() == 0;
    };

    Predicate<RiskControlMatrix> isDepartmentLevelAssessment = riskControlMatrix -> {
        return riskControlMatrix.getDepartmentID() > 0
                && riskControlMatrix.getProductID() == 0
                && riskControlMatrix.getProcessID() == 0;
    };

    Predicate<RiskControlMatrix> isOrganisationLevelAssessment = riskControlMatrix -> {
        return riskControlMatrix.getOrganisationID() > 0 && riskControlMatrix.getDepartmentID() == 0
                && riskControlMatrix.getProductID() == 0 && riskControlMatrix.getProcessID() == 0;
    };

    public RCSAResultResponse getRCSAResult(int riskControlMatrixId) throws ComplisutraException{

        RiskControlMatrix riskControlMatrix = riskControlMatrixRepository.findById(riskControlMatrixId)
                .orElseThrow(() -> new ResourceNotFoundException("riskControlMatrix", "riskControlMatrixID", riskControlMatrixId+""));

        Map<String, List<RCSAResult>> typeWiseResult = getRCSATypeMap(riskControlMatrixId);

        RCSAResultResponse rcsaResultResponse = null;

        if(isProcessLevelAssessment.test(riskControlMatrix)){
            RCSAResult rcsaResult = typeWiseResult.get(PROCESS).get(0);
            String processName = riskControlMatrixRepository.getProcessName(rcsaResult.getReferenceId()).get(0);
            rcsaResultResponse =  populateResult(rcsaResult, processName);
            rcsaResultResponse.setRcsaResultResponse(getRiskDetailsByProcessID(rcsaResult.getReferenceId(),riskControlMatrixId));
        }else if(isProductLevelAssessment.test(riskControlMatrix)){
            RCSAResult productResult= typeWiseResult.get(PRODUCT).get(0);
            String productName = riskControlMatrixRepository.getProductName(productResult.getReferenceId()).get(0);
            rcsaResultResponse = populateResult(productResult, productName);
            List<RCSAResultResponse> result = new ArrayList<>();

            typeWiseResult.get(PROCESS).forEach(rcsaResult -> {
                String processName = riskControlMatrixRepository.getProcessName(rcsaResult.getReferenceId()).get(0);
                RCSAResultResponse temp =  populateResult(rcsaResult, processName);
                temp.setRcsaResultResponse(getRiskDetailsByProcessID(rcsaResult.getReferenceId(),riskControlMatrixId));
                result.add(temp);

            });
            rcsaResultResponse.setRcsaResultResponse(result);

        }else if(isDepartmentLevelAssessment.test(riskControlMatrix)){
            RCSAResult departmentResult = typeWiseResult.get(DEPARTMENT).get(0);
            String departmentName = riskControlMatrixRepository.getOrganisationName(departmentResult.getReferenceId(), "Department").get(0);
            rcsaResultResponse = populateResult(departmentResult, departmentName);
            List<RCSAResultResponse> result = new ArrayList<>();

            if(typeWiseResult.get(PRODUCT) != null){

                typeWiseResult.get(PRODUCT).forEach(obj -> {
                    String productName = riskControlMatrixRepository.getProductName(obj.getReferenceId()).get(0);
                    RCSAResultResponse product = populateResult(obj, productName);
                    List<RCSAResultResponse> productData = new ArrayList<>();
                    typeWiseResult.get(PROCESS).forEach(obj2 -> {
                        if(obj2.getParentReferenceId() != null && obj.getReferenceId().intValue() == obj2.getParentReferenceId()
                            && StringUtils.equals(obj.getType(), obj2.getParentRefrenceType())
                        ){
                            String processName = riskControlMatrixRepository.getProcessName(obj2.getReferenceId()).get(0);
                            RCSAResultResponse temp =  populateResult(obj2, processName);
                            temp.setRcsaResultResponse(getRiskDetailsByProcessID(obj2.getReferenceId(),riskControlMatrixId));
                            productData.add(temp);
                        }
                    });
                    product.setRcsaResultResponse(productData);
                    result.add(product);
                });
            }


            if(typeWiseResult.get(PROCESS) != null){
                typeWiseResult.get(PROCESS).forEach(rcsaResult -> {
                    if(rcsaResult.getParentReferenceId() == departmentResult.getReferenceId()){
                        String processName = riskControlMatrixRepository.getProcessName(rcsaResult.getReferenceId()).get(0);
                        RCSAResultResponse temp =  populateResult(rcsaResult, processName);
                        temp.setRcsaResultResponse(getRiskDetailsByProcessID(rcsaResult.getReferenceId(),riskControlMatrixId));
                        result.add(temp);
                    }
                });
            }
            rcsaResultResponse.setRcsaResultResponse(result);
        }else if(isOrganisationLevelAssessment.test(riskControlMatrix)){
            String organisationName = riskControlMatrixRepository.getOrganisationName(riskControlMatrix.getOrganisationID(), "Organisation").get(0);
             rcsaResultResponse = RCSAResultResponse.builder()
                    .type("organisation")
                     .name(organisationName)
                    .residualRisk(new BigDecimal(riskControlMatrix.getOrganisationResidualRisk()))
                    .interpretation(riskControlMatrix.getOrganisationResidualRiskInterpretation())
                    .build();

            List<RCSAResultResponse> result = new ArrayList<>();
            // todo for tree
            typeWiseResult.get(DEPARTMENT).forEach(departmentObj -> {
                String departmentName = riskControlMatrixRepository.getOrganisationName(departmentObj.getReferenceId(), "Department").get(0);
                RCSAResultResponse department = populateResult(departmentObj, departmentName);
                List<RCSAResultResponse> departmentData = new ArrayList<>();

                if(typeWiseResult.get(PRODUCT) != null){

                    typeWiseResult.get(PRODUCT).forEach(obj -> {
                        if(obj.getParentReferenceId() != null && departmentObj.getReferenceId().intValue() == obj.getParentReferenceId().intValue()
                                && StringUtils.equals(departmentObj.getType(), obj.getParentRefrenceType())
                        ){
                            String productName = riskControlMatrixRepository.getProductName(obj.getReferenceId()).get(0);
                            RCSAResultResponse product = populateResult(obj, productName);
                            List<RCSAResultResponse> productData = new ArrayList<>();
                            if(typeWiseResult.get(PROCESS) != null){
                                typeWiseResult.get(PROCESS).forEach(obj2 -> {
                                    if(obj2.getParentReferenceId() != null && obj.getReferenceId().intValue() == obj2.getParentReferenceId()
                                            && StringUtils.equals(obj.getType(), obj2.getParentRefrenceType())
                                    ){
                                        String processName = riskControlMatrixRepository.getProcessName(obj2.getReferenceId()).get(0);
                                        RCSAResultResponse temp =  populateResult(obj2, processName);
                                        temp.setRcsaResultResponse(getRiskDetailsByProcessID(obj2.getReferenceId(),riskControlMatrixId));
                                        productData.add(temp);
                                    }
                                });
                            }

                            product.setRcsaResultResponse(productData);
                            departmentData.add(product);
                        }
                    });
                }

                if(typeWiseResult.get(PROCESS) != null){
                    typeWiseResult.get(PROCESS).forEach(obj2 -> {
                        if(obj2.getParentReferenceId() == departmentObj.getReferenceId()){
                            String processName = riskControlMatrixRepository.getProcessName(obj2.getReferenceId()).get(0);
                            RCSAResultResponse temp =  populateResult(obj2, processName);
                            temp.setRcsaResultResponse(getRiskDetailsByProcessID(obj2.getReferenceId(),riskControlMatrixId));
                            departmentData.add(temp);
                        }
                    });
                }
                department.setRcsaResultResponse(departmentData);
                result.add(department);
            });

            rcsaResultResponse.setRcsaResultResponse(result);
        }
        return rcsaResultResponse;
    }

    private List<RCSAResultResponse> getRiskDetailsByProcessID(Integer processID, Integer riskControlMatrixId) {
        List<Object[]> riskDetails = riskControlMatrixRepository.getRiskDetail(processID,riskControlMatrixId);

        return riskDetails.stream().map(objects -> {
            return RCSAResultResponse.builder()
                    .name(ComplisutraUtil.optString.apply(objects[2]))
                    .residualRisk(ComplisutraUtil.optBigDec.apply(objects[4]))
                    .interpretation(ComplisutraUtil.optString.apply(objects[5]))
                    .type(RISK)
                    .build();
        }).collect(Collectors.toList());
    }

    private Map<String, List<RCSAResult>> getRCSATypeMap(int riskControlMatrixId) {
        List<RCSAResult> rcsaResults = rcsaResultRepository.findByRiskControlMatrixIdAndIsActive(riskControlMatrixId,true);
        Map<String, List<RCSAResult> > typeWiseResult = rcsaResults.stream().collect(Collectors.groupingBy(RCSAResult::getType));
        return typeWiseResult;
    }

    private RCSAResultResponse populateResult(RCSAResult rcsaResult, String name) {
        return RCSAResultResponse.builder()
                .type(rcsaResult.getType())
                .residualRisk(rcsaResult.getResidualRisk())
                .interpretation(rcsaResult.getResidualRiskInterpretation())
                .name(name)
                .build();
    }

    @Override
    @Transactional
    public String performRCSA(Integer riskControlMatrixID) throws ComplisutraException {

//        rcsaResultRepository.deleteRCSAResultByRiskControlMatrixId(riskControlMatrixID);
        rcsaResultRepository.softDeleteById(riskControlMatrixID);


        RiskControlMatrix riskControlMatrix = riskControlMatrixRepository.findById(riskControlMatrixID)
                .orElseThrow(() -> new ResourceNotFoundException("riskControlMatrix", "riskControlMatrixID", riskControlMatrixID+""));
        // todo to change : query change with ammping and process table all process should be group and take value from matrix table
        List<RiskControlMatrixRisk> risks = getRisksForAssessment(riskControlMatrixID, riskControlMatrix);

        Map<Integer, List<RiskControlMatrixRisk>> processWiseRisksData = risks.stream().collect(Collectors.groupingBy(RiskControlMatrixRisk::getProcessID));

        Map<Integer, List<RiskControlMatrixRisk>> processWiseRisks = new HashMap<>();
        List<RiskControlMatrixRisk> risksForAssessment = new ArrayList<>();
        processWiseRisksData.forEach(
            (k, v) -> {
                List<RiskControlMatrixRisk> temp = new ArrayList<>();
                Map<String, Integer> riskIDs = new HashMap<>();
                v.forEach(
                    riskControlMatrixRisk -> {
                        String key = riskControlMatrixRisk.getRiskControlMatrixRiskID()+"_"+riskControlMatrixRisk.getOrganisationID();
                        if (!riskIDs.containsKey(key)) {
                            temp.add(riskControlMatrixRisk);
                        }
                        riskIDs.put(key, riskControlMatrixRisk.getRiskControlMatrixRiskID());
                });
                risksForAssessment.addAll(temp);
                processWiseRisks.put(k, temp);
        });

        List<ResidualRiskRating> residualRiskRatings =  residualRiskRatingRepository.findAll();

        Map<String, ResidualRiskRating> ratings = residualRiskRatings.stream().collect(Collectors.toMap(ResidualRiskRating::getInterpretingResidualRisk, Function.identity(), (x, y) -> y));

        Map<String, Object> overallAssessment =     riskLevelAssessment(risksForAssessment, residualRiskRatings, ratings);

        if(isProcessLevelAssessment.test(riskControlMatrix)){
              persistRCSAResult(
                  riskControlMatrixID,
                  residualRiskRatings,
                  riskControlMatrix.getProcessID(),
                  new BigDecimal(overallAssessment.get("weightedAvg").toString()),
                  PROCESS);
        }else if(isProductLevelAssessment.test(riskControlMatrix)){
            persistRCSAResult(
                    riskControlMatrixID,
                    residualRiskRatings,
                    riskControlMatrix.getProductID(),
                    new BigDecimal(overallAssessment.get("weightedAvg").toString()),
                    PRODUCT);
            assessment(riskControlMatrixID,processWiseRisks, residualRiskRatings, ratings, PROCESS);
            Map<Integer, Set<Integer>> mapping = new HashMap<>();
            processWiseRisks.keySet().forEach(processID ->{
                Set<Integer> t = new HashSet<>();
                t.add(riskControlMatrix.getProductID());
                mapping.put(processID,t);
            });

            updateMappingForRCSAResult(riskControlMatrixID, mapping, PROCESS, PRODUCT);
        }else if(isDepartmentLevelAssessment.test(riskControlMatrix)){

            // fetch product from process
            Map<Integer, List<RiskControlMatrixRisk>> productWiseRisks = getProductWiseRisks(processWiseRisks);
            Map<Integer, Set<Integer>> processProductMapping = assessment(riskControlMatrixID,productWiseRisks, residualRiskRatings, ratings, PRODUCT);

            assessment(riskControlMatrixID,processWiseRisks, residualRiskRatings, ratings, PROCESS);

            updateMappingForRCSAResult(riskControlMatrixID, processProductMapping, PROCESS, PRODUCT);

            Map<Integer, Set<Integer>> mapping = new HashMap<>();
            processWiseRisks.keySet().forEach(processID ->{
                Set<Integer> t = new HashSet<>();
                t.add(riskControlMatrix.getDepartmentID());
                mapping.put(processID,t);
            });

            updateMappingForRCSAResult(riskControlMatrixID, mapping, PROCESS, DEPARTMENT);

            persistRCSAResult(
                    riskControlMatrixID,
                    residualRiskRatings,
                    riskControlMatrix.getDepartmentID(),
                    new BigDecimal(overallAssessment.get("weightedAvg").toString()),
                    DEPARTMENT);
        }else if(isOrganisationLevelAssessment.test(riskControlMatrix)){

            // get all department wise risk
            Map<Integer, List<RiskControlMatrixRisk>> departmentWiseRisks = getDepartmentWiseRisks(processWiseRisks);

            // all department assessments lock on rcsa result table
            Map<Integer, Set<Integer>> processDeptMapping = assessment(riskControlMatrixID,departmentWiseRisks, residualRiskRatings, ratings, DEPARTMENT);

            // fetch product from process
            Map<Integer, List<RiskControlMatrixRisk>> productWiseRisks = getProductWiseRisks(processWiseRisks);

            Map<Integer, Set<Integer>> processProductMapping =  assessment(riskControlMatrixID,productWiseRisks, residualRiskRatings, ratings, PRODUCT);

            assessment(riskControlMatrixID,processWiseRisks, residualRiskRatings, ratings, PROCESS);

            updateMappingForRCSAResult(riskControlMatrixID, processProductMapping, PROCESS, PRODUCT);

            List<Object[]> departmentProductMapping = riskControlMatrixRepository.getDepartmentProductMappingByProcess(processDeptMapping.keySet().toArray(new Integer[0]));
            if(departmentProductMapping.size() > 0){
                Map<Integer, Set<Integer>> productDeptMapping = new HashMap<>();
                departmentProductMapping.forEach(objects -> {
                    Set<Integer> tempData = new HashSet<>();
                    tempData.add(ComplisutraUtil.optInt.apply(objects[1]));
                    productDeptMapping.put(ComplisutraUtil.optInt.apply(objects[2]), tempData);
                });

                updateMappingForRCSAResult(riskControlMatrixID, productDeptMapping, PRODUCT, DEPARTMENT);
                updateMappingForRCSAResult(riskControlMatrixID, processDeptMapping, PROCESS, DEPARTMENT);
            }

            riskControlMatrix.setOrganisationResidualRisk(overallAssessment.get("weightedAvg").toString());
            riskControlMatrix.setOrganisationResidualRiskInterpretation(overallAssessment.get("interpretation").toString());
            riskControlMatrixRepository.save(riskControlMatrix);
        }
        return null;
    }

    private void updateMappingForRCSAResult(Integer riskControlMatrixID, Map<Integer, Set<Integer>> processProductMapping, String type, String refrenceType) {
        Map<String, List<RCSAResult>> typeWiseResult = getRCSATypeMap(riskControlMatrixID);
        if(typeWiseResult != null){
            List<RCSAResult> rcsaResults = typeWiseResult.get(type);
            for(RCSAResult rcsaResult : rcsaResults){
                if(processProductMapping != null && processProductMapping.containsKey(rcsaResult.getReferenceId()) && rcsaResult.getParentReferenceId() == null){
                    Set<Integer> tempData = processProductMapping.get(rcsaResult.getReferenceId());
                    if(tempData.size() == 1){
                        rcsaResult.setParentReferenceId(tempData.stream().findFirst().get());
                        rcsaResult.setParentRefrenceType(refrenceType);
                        rcsaResultRepository.save(rcsaResult);
                    }else{
                        AtomicBoolean isFirstEntry = new AtomicBoolean(true);
                        tempData.forEach(id -> {

                            try {

                                if(isFirstEntry.get()){
                                    rcsaResult.setParentReferenceId(id);
                                    rcsaResult.setParentRefrenceType(refrenceType);
                                    rcsaResultRepository.save(rcsaResult);
                                }else{
                                    RCSAResult clone = (RCSAResult) rcsaResult.clone();
                                    clone.setRcsaResultID(0);
                                    clone.setParentReferenceId(id);
                                    rcsaResult.setParentRefrenceType(refrenceType);
                                    rcsaResultRepository.save(clone);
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

    private Map<Integer, List<RiskControlMatrixRisk>> getProductWiseRisks(Map<Integer, List<RiskControlMatrixRisk>> processWiseRisks) {

        List<Object[]> productIds = riskControlMatrixRepository.getProductFromProcess(processWiseRisks.keySet().toArray(new Integer[0]));
        Map<Integer, List<Object[]>> data = productIds.stream().collect(Collectors.groupingBy(objects -> ComplisutraUtil.optInt.apply(objects[1])));
        Map<Integer, List<RiskControlMatrixRisk>> productWiseRisks = new HashMap<>();
        data.forEach( (k, v) -> {
            List<RiskControlMatrixRisk> temp = new ArrayList<>();
            productWiseRisks.put(k, temp);
            v.forEach(objects -> {
                productWiseRisks.get(k).addAll(processWiseRisks.get(ComplisutraUtil.optInt.apply(objects[0])));
            });

        });
        return productWiseRisks;
    }
    private Map<Integer, List<RiskControlMatrixRisk>> getDepartmentWiseRisks(Map<Integer, List<RiskControlMatrixRisk>> processWiseRisks) {

        List<Object[]> departmentIds = riskControlMatrixRepository.getDepartmentsFromProcess(processWiseRisks.keySet().toArray(new Integer[0]));
        Map<Integer, List<Object[]>> data = departmentIds.stream().collect(Collectors.groupingBy(objects -> ComplisutraUtil.optInt.apply(objects[1])));
        Map<Integer, List<RiskControlMatrixRisk>> departmentWiseRisks = new HashMap<>();
        data.forEach( (k, v) -> {
            List<RiskControlMatrixRisk> temp = new ArrayList<>();
            departmentWiseRisks.put(k, temp);
            v.forEach(objects -> {
                departmentWiseRisks.get(k).addAll(processWiseRisks.get(ComplisutraUtil.optInt.apply(objects[0])));
            });

        });
        return departmentWiseRisks;
    }

   /* private void assessment(Integer riskControlMatrixID, Map<Integer, List<RiskControlMatrixRisk>> processWiseRisks, List<ResidualRiskRating> residualRiskRatings, Map<String, ResidualRiskRating> ratings) {
        AtomicReference<BigDecimal> weightedSum = new AtomicReference<>(BigDecimal.ZERO);
        processWiseRisks.forEach(
            (k, v) -> {
              v.forEach(
                  riskControlMatrixRisk -> {
                    BigDecimal residualRisk = riskControlMatrixRisk.getResidualRisk();
                    ResidualRiskRating riskRating =
                        ratings.get(riskControlMatrixRisk.getResidualRiskInterpretation());
                    BigDecimal calcValue = residualRisk.multiply(riskRating.getWeightsInDecimal());
                    weightedSum.set(weightedSum.get().add(calcValue));
                  });

                BigDecimal weightedAvg =
                weightedSum.get().divide(new BigDecimal(v.size()), 4, RoundingMode.HALF_UP);
                BigDecimal weightedAvgPer = weightedAvg.multiply(new BigDecimal(100));

                persistRCSAResult(riskControlMatrixID, residualRiskRatings, k, weightedAvgPer, PROCESS);
            });
    }*/
    private Map<Integer, Set<Integer>> assessment(Integer riskControlMatrixID, Map<Integer, List<RiskControlMatrixRisk>> productWiseRisks, List<ResidualRiskRating> residualRiskRatings, Map<String, ResidualRiskRating> ratings, String type) {
        Map<Integer, Set<Integer>> additionalData = new HashMap<>();

        productWiseRisks.forEach(
            (k, v) -> {
                AtomicReference<BigDecimal> weightedSum = new AtomicReference<>(BigDecimal.ZERO);
                v.forEach(
                  riskControlMatrixRisk -> {
                    BigDecimal residualRisk = riskControlMatrixRisk.getResidualRisk();
                    ResidualRiskRating riskRating =
                        ratings.get(riskControlMatrixRisk.getResidualRiskInterpretation());
                    BigDecimal calcValue = residualRisk.multiply(riskRating.getWeightsInDecimal());
                    weightedSum.set(weightedSum.get().add(calcValue));

                    if (!additionalData.containsKey(riskControlMatrixRisk.getProcessID())) {
                      Set<Integer> temp = new HashSet<>();
                      additionalData.put(riskControlMatrixRisk.getProcessID(), temp);
                    }
                    additionalData.get(riskControlMatrixRisk.getProcessID()).add(k);
                  });

              BigDecimal weightedAvg =
                  weightedSum.get().divide(new BigDecimal(v.size()), 4, RoundingMode.HALF_UP);
              BigDecimal weightedAvgPer = weightedAvg.multiply(new BigDecimal(100));
              persistRCSAResult(riskControlMatrixID, residualRiskRatings, k, weightedAvgPer, type);
            });
        return additionalData;
    }

    private void persistRCSAResult(Integer riskControlMatrixID, List<ResidualRiskRating> residualRiskRatings, Integer referenceID, BigDecimal weightedAvgPer, String type) {
        RCSAResult rcsaResult = new RCSAResult();
        rcsaResult.setRiskControlMatrixId(riskControlMatrixID);
        rcsaResult.setType(type);
        rcsaResult.setResidualRisk(weightedAvgPer);
        rcsaResult.setResidualRiskInterpretation(getAggregateRRInterPretation(residualRiskRatings, weightedAvgPer.doubleValue()));
        rcsaResult.setReferenceId(referenceID);
        rcsaResult.setActive(Boolean.TRUE);
        rcsaResultRepository.save(rcsaResult);
    }

    private Map<String, Object> riskLevelAssessment(List<RiskControlMatrixRisk> risks, List<ResidualRiskRating> residualRiskRatings, Map<String, ResidualRiskRating> ratings) {
        Map<String, Object> overallAssessment = new HashMap<>();
        AtomicReference<BigDecimal> weightedSum = new AtomicReference<>(BigDecimal.ZERO);
        for (RiskControlMatrixRisk risk : risks) {
            BigDecimal riskProbability = new BigDecimal(risk.getRiskProbability());
            BigDecimal riskSeverity = new BigDecimal(risk.getRiskSeverity());
            BigDecimal inherentRisk = riskSeverity.multiply(riskProbability);

            List<RiskControlMatrixControl> controls = riskControlMatrixControlRepository.findByRiskControlMatrixRiskId(risk.getRiskControlMatrixRiskID());

            BigDecimal controlEffectiveness = BigDecimal.ONE;
            List<BigDecimal> highestControlValue = new ArrayList<>();

            for (RiskControlMatrixControl control : controls) {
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
            if(highestControlValue.size() > 0){
                residualRisk = inherentRisk.divide(highestControlValue.get(0), 4, RoundingMode.HALF_UP);
                residualRiskInterPretation = getResidualRiskInterPretation(residualRiskRatings, residualRisk.doubleValue());
            }else{
                residualRisk = inherentRisk;
                residualRiskInterPretation = "No control";
            }

            risk.setResidualRiskInterpretation(residualRiskInterPretation);
            risk.setResidualRisk(residualRisk);

            ResidualRiskRating riskRating =
                    ratings.get(residualRiskInterPretation);
            BigDecimal calcValue = residualRisk.multiply(riskRating.getWeightsInDecimal());
            weightedSum.set(weightedSum.get().add(calcValue));
            riskControlMatrixRiskRepository.save(risk);
        }
//        BigDecimal weightedAvg =
//                weightedSum.get().divide(new BigDecimal(risks.size()), 4, RoundingMode.HALF_UP);
//        BigDecimal weightedAvgPer = weightedAvg.multiply(new BigDecimal(100));
//        overallAssessment.put("weightedAvg", weightedAvgPer);
//        overallAssessment.put("interpretation", getAggregateRRInterPretation(residualRiskRatings, weightedAvgPer.doubleValue()));
        BigDecimal weightedAvg = weightedSum.get().divide(new BigDecimal(risks.size()), 4, RoundingMode.HALF_UP);
        overallAssessment.put("weightedAvg", weightedAvg); // Removed multiplication by 100
        overallAssessment.put("interpretation",
                getAggregateRRInterPretation(residualRiskRatings, weightedAvg.doubleValue()));
        return overallAssessment;
    }

    private String getResidualRiskInterPretation(List<ResidualRiskRating> residualRiskRatings, double residualRisk) {
        String residualRiskInterPretation = "";
        for(ResidualRiskRating residualRiskRating : residualRiskRatings){
            int score = residualRiskRating.getScore();
            String operator = residualRiskRating.getScoreOperator();
            String expression = ComplisutraUtil.buildExpression(residualRisk, score, operator);
            boolean result = ComplisutraUtil.evaluateExpression.apply(expression);
            if(result){
                residualRiskInterPretation = residualRiskRating.getInterpretingResidualRisk();
                break;
            }

        }

        return residualRiskInterPretation;
    }
    private String getAggregateRRInterPretation(List<ResidualRiskRating> residualRiskRatings, double aggregateResidualRisk) {
        String residualRiskInterPretation = "";
        for(ResidualRiskRating residualRiskRating : residualRiskRatings){
            Integer minScore = residualRiskRating.getAggregateResidualRiskScoreMin();
            Integer maxScore = residualRiskRating.getAggregateResidualRiskScoreMax();
            String minOperator = residualRiskRating.getAggregateResidualRiskScoreMinOperator();
            String maxOperator = residualRiskRating.getAggregateResidualRiskScoreMaxOperator();
            String expression = "";
            if(minScore == null){
                expression = ComplisutraUtil.buildExpression(aggregateResidualRisk, maxScore, maxOperator);
            }else if(maxScore == null){
                expression = ComplisutraUtil.buildExpression(aggregateResidualRisk, minScore, minOperator);
            }else{
                expression = ComplisutraUtil.buildExpression(aggregateResidualRisk, minScore, minOperator);
                expression += " && ";
                expression += ComplisutraUtil.buildExpression(aggregateResidualRisk, maxScore, maxOperator);
            }

            boolean result = ComplisutraUtil.evaluateExpression.apply(expression);
            if(result){
                residualRiskInterPretation = residualRiskRating.getInterpretingResidualRisk();
                break;
            }

        }

        return residualRiskInterPretation;
    }

    @Override
    public boolean inActive(int riskControlMatrixID) throws ComplisutraException {
        RiskControlMatrix riskControlMatrix = riskControlMatrixRepository.findById(riskControlMatrixID).orElseThrow(
                () -> new ResourceNotFoundException("RiskControlMatrix","riskControlMatrixID" ,riskControlMatrixID+"")
        );
        riskControlMatrix.setActive(Boolean.FALSE);
        riskControlMatrixRepository.save(riskControlMatrix);
        return true;
    }

    @Override
    public RiskControlMatrixReqDto fetchByID(Integer organisationID, Integer departmentID, Integer productID, Integer processID) throws ComplisutraException {

        RiskControlMatrixReqDto response = new RiskControlMatrixReqDto();
        List<Integer> departmentIds = new ArrayList<>();
        List<RiskControlMatrixRiskDto> risks = new ArrayList<>();
        if (organisationID != null && organisationID.intValue() > 0 && departmentID == null) {
            departmentIds = riskControlMatrixRepository.findDeptIdsByOrgId(organisationID);
        }else{
            departmentIds.add(departmentID);
        }

        List<Object[]> riskDetails = riskControlMatrixRepository.fetchAllRisks(departmentIds.toArray(new Integer[0]), productID, processID);

        Set<Integer> skipDuplicateRisk = new HashSet<>();
        List<RiskControlMatrixRiskDto> finalRisks = risks;
        riskDetails.forEach(riskDetail -> {
            int riskID = ComplisutraUtil.optInt.apply(riskDetail[0]);
            if(!skipDuplicateRisk.contains(riskID)){
                RiskControlMatrixRiskDto riskDto = new RiskControlMatrixRiskDto();
                riskDto.setRiskID(riskID);
                riskDto.setLevel1BaselBusinessLine(ComplisutraUtil.optString.apply(riskDetail[1]));
                riskDto.setLevel2BaselBusinessLine(ComplisutraUtil.optString.apply(riskDetail[2]));
                riskDto.setLevel1EventCategory(ComplisutraUtil.optString.apply(riskDetail[3]));
                riskDto.setLevel2EventCategory(ComplisutraUtil.optString.apply(riskDetail[4]));
                riskDto.setRiskDescription(ComplisutraUtil.optString.apply(riskDetail[5]));
                riskDto.setRiskOwner(ComplisutraUtil.optString.apply(riskDetail[6]));
                riskDto.setFrequency(ComplisutraUtil.optString.apply(riskDetail[7]));
                riskDto.setRiskNumber(ComplisutraUtil.optString.apply(riskDetail[8]));
                riskDto.setRiskProbability(ComplisutraUtil.optString.apply(riskDetail[9]));
                riskDto.setRiskSeverity(ComplisutraUtil.optString.apply(riskDetail[10]));
                riskDto.setProcessID(ComplisutraUtil.optInt.apply(riskDetail[21]));
                riskDto.setControls(_getControlDetails(riskDetails, riskID));
                finalRisks.add(riskDto);
            }
            skipDuplicateRisk.add(riskID);
        });

        response.setRisks(finalRisks);
        return response;
    }


    private List<RiskControlMatrixRiskDto> getUniqueRiskDetailsByDepartment(Integer departmentID) {
        Set<RiskControlMatrixRiskDto> uniqueRisks = new HashSet<>();
        List<Object[]> productIdOb = riskControlMatrixRepository.findProductIdsByDepartmentId(departmentID);
        List<Integer> productIds = productIdOb.stream()
                .map(obj -> (Integer) obj[0])
                .collect(Collectors.toList());
        productIds.forEach(productId -> uniqueRisks.addAll(getUniqueRiskDetailsByProduct(productId)));
        return new ArrayList<>(uniqueRisks);
    }

    private List<RiskControlMatrixRiskDto> getUniqueRiskDetailsByProduct(Integer productID) {
        Set<RiskControlMatrixRiskDto> uniqueRisks = new HashSet<>();
        List<Object[]> processes = riskControlMatrixRepository.findProcessesByProductId(productID);
        processes.forEach(process -> uniqueRisks.addAll(getUniqueRiskDetails((Integer) process[0], null)));
        return new ArrayList<>(uniqueRisks);
    }

    private List<RiskControlMatrixRiskDto> getUniqueRiskDetails(Integer processId, Integer subProcessId) {
        Set<RiskControlMatrixRiskDto> uniqueRisks = new HashSet<>();
        List<Object[]> riskDetails = riskControlMatrixRepository.getRiskDetails(processId, subProcessId);
        riskDetails.forEach(riskDetail -> {
            RiskControlMatrixRiskDto riskDto = new RiskControlMatrixRiskDto();
            riskDto.setRiskID(ComplisutraUtil.optInt.apply(riskDetail[0]));
            riskDto.setLevel1BaselBusinessLine(ComplisutraUtil.optString.apply(riskDetail[1]));
            riskDto.setLevel2BaselBusinessLine(ComplisutraUtil.optString.apply(riskDetail[2]));
            riskDto.setLevel1EventCategory(ComplisutraUtil.optString.apply(riskDetail[3]));
            riskDto.setLevel2EventCategory(ComplisutraUtil.optString.apply(riskDetail[4]));
            riskDto.setRiskDescription(ComplisutraUtil.optString.apply(riskDetail[5]));
            riskDto.setRiskOwner(ComplisutraUtil.optString.apply(riskDetail[6]));
            riskDto.setFrequency(ComplisutraUtil.optString.apply(riskDetail[7]));
            riskDto.setRiskNumber(ComplisutraUtil.optString.apply(riskDetail[8]));
            riskDto.setRiskProbability(ComplisutraUtil.optString.apply(riskDetail[9]));
            riskDto.setRiskSeverity(ComplisutraUtil.optString.apply(riskDetail[10]));
            List<Object[]> controlDetails = riskControlMatrixRepository.getControlDetails(ComplisutraUtil.optInt.apply(riskDetail[11]));
            riskDto.setControls(getControlDetails(controlDetails));
            uniqueRisks.add(riskDto);
        });
        return new ArrayList<>(uniqueRisks);
    }

    private List<RiskControlMatrixControlDto> getControlDetails(List<Object[]> riskControlDetails) {
        List<RiskControlMatrixControlDto> controlResponseDtos = riskControlDetails.stream()
                .map(controls -> {
                    RiskControlMatrixControlDto controlResponseDto = new RiskControlMatrixControlDto();
                    controlResponseDto.setControlID(ComplisutraUtil.optInt.apply(controls[0]));
                    controlResponseDto.setControlDescription(ComplisutraUtil.optString.apply(controls[1]));
                    controlResponseDto.setControlOwner(ComplisutraUtil.optString.apply(controls[2]));
                    controlResponseDto.setControlFrequency(ComplisutraUtil.optString.apply(controls[3]));
                    controlResponseDto.setLevelOfReview(ComplisutraUtil.optString.apply(controls[4]));
                    controlResponseDto.setLevelOfAutomation(ComplisutraUtil.optString.apply(controls[5]));
                    controlResponseDto.setLevelOfDetection(ComplisutraUtil.optString.apply(controls[6]));
                    controlResponseDto.setCosoComponent(ComplisutraUtil.optString.apply(controls[7]));
                    controlResponseDto.setControlNumber(ComplisutraUtil.optString.apply(controls[8]));
                    return controlResponseDto;
                }).collect(Collectors.toList());

        Map<Integer, List<RiskControlMatrixControlDto>> map = controlResponseDtos.stream().collect(Collectors.groupingBy(RiskControlMatrixControlDto::getControlID));
        List<RiskControlMatrixControlDto> response = new ArrayList<>();

        map.forEach(
                (k, v) -> {
                    RiskControlMatrixControlDto controlResponseDto = v.get(0);
                    if (controlResponseDto.getControlID() > 0) {
                        response.add(controlResponseDto);
                    }
                });
        return response;
    }

    private List<RiskControlMatrixControlDto> _getControlDetails(List<Object[]> riskDetails, int riskID) {
        Set<Integer> controls = new HashSet<>();
        List<RiskControlMatrixControlDto> controlResponseDtos = riskDetails.stream()
                .filter(riskDetail -> {
                    return riskID == ComplisutraUtil.optInt.apply(riskDetail[0])
                            &&  ComplisutraUtil.optInt.apply(riskDetail[11]) > 0
                            && !controls.contains(ComplisutraUtil.optInt.apply(riskDetail[11]));
                })
                .map(riskDetail -> {
                    RiskControlMatrixControlDto controlResponseDto = new RiskControlMatrixControlDto();
                    controlResponseDto.setControlID(ComplisutraUtil.optInt.apply(riskDetail[11]));
                    controlResponseDto.setControlDescription(ComplisutraUtil.optString.apply(riskDetail[12]));
                    controlResponseDto.setControlOwner(ComplisutraUtil.optString.apply(riskDetail[13]));
                    controlResponseDto.setControlFrequency(ComplisutraUtil.optString.apply(riskDetail[14]));
                    controlResponseDto.setLevelOfReview(ComplisutraUtil.optString.apply(riskDetail[15]));
                    controlResponseDto.setLevelOfAutomation(ComplisutraUtil.optString.apply(riskDetail[16]));
                    controlResponseDto.setLevelOfDetection(ComplisutraUtil.optString.apply(riskDetail[17]));
                    controlResponseDto.setCosoComponent(ComplisutraUtil.optString.apply(riskDetail[18]));
                    controlResponseDto.setControlNumber(ComplisutraUtil.optString.apply(riskDetail[19]));
                    controls.add(controlResponseDto.getControlID());
                    return controlResponseDto;
                }).collect(Collectors.toList());

        return controlResponseDtos;
    }

}


