package com.complisutra.risk.app.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.common.util.ComplisutraUtil;

import com.complisutra.control.app.domain.entity.RiskControlMapping;
import com.complisutra.control.app.domain.repository.RiskControlMappingRepository;
import com.complisutra.risk.app.domain.entity.Risk;
import com.complisutra.risk.app.domain.entity.RiskMapping;
import com.complisutra.risk.app.domain.repository.RiskMappingRepository;
import com.complisutra.risk.app.domain.repository.RiskRepository;
import com.complisutra.risk.app.service.model.RiskDto;
import com.complisutra.risk.app.service.model.RiskMappingDto;
import com.complisutra.risk.app.service.model.RiskResponseDto;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.complisutra.common.constants.TokenConstant.RISK;


@Service
public class RiskService implements IRiskService {

    @Autowired
    private RiskRepository riskRepository;

    @Autowired
    private RiskControlMappingRepository riskControlMappingRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private RiskMappingRepository riskMappingRepository;

    @Override
    public RiskDto createRisk(RiskDto riskDto) throws ComplisutraException {

        Optional<Risk> existingRisk = riskRepository.findByRiskDescriptionAndIsActive(riskDto.getRiskDescription(), true);
        if (existingRisk.isPresent()) {
            throw new ComplisutraException("Risk already registered with given name: " + riskDto.getRiskDescription());
        }
        Risk risk = new Risk();
        ClazzAssembler.dtoToEntityMapping(riskDto, risk);
        risk.setRiskID(0);
        String serialNo = tokenService.generateToken(RISK,0).getToken();
        risk.setRiskNumber(serialNo);
        risk.setActive(Boolean.TRUE);
        riskRepository.save(risk);
        saveRiskMapping(riskDto, risk);
        ClazzAssembler.persistenceObjToDto(risk, riskDto);
        return riskDto;
    }


    @Override
    public RiskMappingDto createRiskMapping(RiskMappingDto riskMappingDto) throws ComplisutraException {
        if(riskMappingDto.getRisks() != null && riskMappingDto.getRisks().size() > 0 )
            for (Integer riskId : riskMappingDto.getRisks()) {
                if (riskMappingDto.getReferenceID() != null && riskMappingDto.getReferenceID().intValue() > 0 ) {
                    RiskMapping existingProcessMappings = riskMappingRepository.findRiskByRiskIDAndProcessID(riskId, riskMappingDto.getReferenceID(), riskMappingDto.getChildReferenceID());
                    RiskMapping existingCircularRiskMappings = riskMappingRepository.findRiskByRiskIDAndCircularID(riskId, riskMappingDto.getReferenceID(), riskMappingDto.getChildReferenceID());

                    if (existingProcessMappings!=null) {
                        throw new ComplisutraException("riskMapping already exists for this Process");
                    } else if (existingCircularRiskMappings!=null) {
                        throw new ComplisutraException("riskMapping already exists for this Circular");
                    }

                    RiskMapping riskMapping = new RiskMapping();
                    if(StringUtils.equalsIgnoreCase(riskMappingDto.getReferenceType(), "PROCESS")){
                        riskMapping.setRiskID(riskId);
                        riskMapping.setProcessID(riskMappingDto.getReferenceID());
                        riskMapping.setSubProcessID(riskMappingDto.getChildReferenceID());
                    }else if(StringUtils.equalsIgnoreCase(riskMappingDto.getReferenceType(), "CIRCULAR")){
                        riskMapping.setRiskID(riskId);
                        riskMapping.setCircularID(riskMappingDto.getReferenceID());
                        riskMapping.setRegulationID(riskMappingDto.getChildReferenceID());
                    }
                    riskMapping.setActive(Boolean.TRUE);
                    riskMappingRepository.save(riskMapping);
                }
            }
        return riskMappingDto;
    }


    private void saveRiskMapping(RiskDto riskDto, Risk risk) {
        RiskMapping riskMapping = new RiskMapping();
        riskMapping.setRiskID(risk.getRiskID());
        riskMapping.setProcessID(riskDto.getProcessID());
        riskMapping.setSubProcessID(riskDto.getSubProcessID());
        riskMapping.setCircularID(riskDto.getCircularID());
        riskMapping.setRegulationID(riskDto.getRegulationID());
        riskMapping.setActive(Boolean.TRUE);
        riskMappingRepository.save(riskMapping);
    }

    @Override
    public RiskDto updateRisk(RiskDto riskDto) throws ComplisutraException {
        Risk risk = riskRepository.findById(riskDto.getRiskID())
                .orElseThrow(() -> new ResourceNotFoundException("Risk", "riskID", riskDto.getRiskID() + ""));
        ClazzAssembler.dtoToEntityMapping(riskDto, risk);
        riskRepository.save(risk);
        List<RiskMapping> riskMappings = riskMappingRepository.getRiskMappingByProcessIDAndCircularID(riskDto.getProcessID(), riskDto.getCircularID(),riskDto.getSubProcessID(), riskDto.getRegulationID(),riskDto.getRiskID());
//        riskMappings.forEach(riskMapping ->{
//            riskMappingRepository.delete(riskMapping);
//        } );
//        saveRiskMapping(riskDto,risk);
        for (RiskMapping existingMapping : riskMappings) {
            existingMapping.setRiskID(riskDto.getRiskID());
            existingMapping.setProcessID(riskDto.getProcessID());
            existingMapping.setSubProcessID(riskDto.getSubProcessID());
            existingMapping.setCircularID(riskDto.getCircularID());
            existingMapping.setRegulationID(riskDto.getRegulationID());
            riskMappingRepository.save(existingMapping);
        }
        ClazzAssembler.persistenceObjToDto(riskDto, risk);
        return riskDto;
    }

    @Override
    public RiskResponseDto findRiskById(int riskID) throws ComplisutraException {
        List<Object[]> risk = riskMappingRepository.findRiskMappingByRiskID(riskID);
        Object[] riskControlLists = risk.get(0);

        RiskResponseDto riskResponseDto = new RiskResponseDto();
        riskResponseDto.setRiskID(ComplisutraUtil.optInt.apply(riskControlLists[0]));
        riskResponseDto.setProcessID(ComplisutraUtil.optInt.apply(riskControlLists[1]));
        riskResponseDto.setSubProcessID(ComplisutraUtil.optInt.apply(riskControlLists[2]));
        riskResponseDto.setLevel1BaselBusinessLine(ComplisutraUtil.optString.apply(riskControlLists[3]));
        riskResponseDto.setLevel2BaselBusinessLine(ComplisutraUtil.optString.apply(riskControlLists[4]));
        riskResponseDto.setLevel1EventCategory(ComplisutraUtil.optString.apply(riskControlLists[5]));
        riskResponseDto.setLevel2EventCategory(ComplisutraUtil.optString.apply(riskControlLists[6]));
        riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(riskControlLists[7]));
        riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(riskControlLists[8]));
        riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(riskControlLists[9]));
        riskResponseDto.setFrequency(ComplisutraUtil.optString.apply(riskControlLists[10]));
        riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(riskControlLists[11]));
        riskResponseDto.setRiskProbability(ComplisutraUtil.optString.apply(riskControlLists[12]));
        riskResponseDto.setRiskSeverity(ComplisutraUtil.optString.apply(riskControlLists[13]));
        riskResponseDto.setProcessName(ComplisutraUtil.optString.apply(riskControlLists[14]));
        riskResponseDto.setCircularID(ComplisutraUtil.optInt.apply(riskControlLists[15]));
        riskResponseDto.setCircularName(ComplisutraUtil.optString.apply(riskControlLists[16]));
        riskResponseDto.setRegulationID(ComplisutraUtil.optInt.apply(riskControlLists[17]));
        riskResponseDto.setRegulationDescription(ComplisutraUtil.optString.apply(riskControlLists[18]));
        riskResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(riskControlLists[19]));
        riskResponseDto.setRiskSubCategory(ComplisutraUtil.optString.apply(riskControlLists[20]));
        return riskResponseDto;
    }


    @Override
    public List<RiskResponseDto> findAllRisk(Integer pageNo, Integer pageSize, String riskDescription, String riskNumber, String riskCategory,String riskSubCategory, Integer processID, Integer circularID, Integer subProcessID, Integer regulationID) throws ComplisutraException {
        Pageable pageable = null;
        if(pageSize!= null && pageSize.intValue() > 0){
            pageable = PageRequest.of(pageNo, pageSize);
        }

        if(processID==null && circularID==null) {
            if( riskCategory!=null && !riskCategory.isEmpty()) {
                List<String> categories = Arrays.asList(riskCategory.split(","));
                List<RiskResponseDto> result = new ArrayList<>();
                for (String category : categories) {
                    Page<Risk> riskPage = riskRepository.findByIsActiveAndRiskDescriptionAndNumber(riskDescription, riskNumber, category,riskSubCategory, pageable);
                    result.addAll(riskPage.getContent().stream()
                            .map(risk -> ClazzAssembler.entityToDtoMapping(risk, new RiskResponseDto()))
                            .collect(Collectors.toList()));
                }
                return result;
            }else {
                Page<Risk> risks = riskRepository.findByIsActiveAndRiskDescriptionAndNumber(riskDescription, riskNumber, riskCategory,riskSubCategory, pageable);
                return risks.stream().map(risk -> ClazzAssembler.entityToDtoMapping(risk, new RiskResponseDto())).collect(Collectors.toList());
            }
        }else if (("Compliance Risk".equalsIgnoreCase(riskCategory) && circularID != null && circularID > 0) || ("Operational Risk".equalsIgnoreCase(riskCategory) && processID != null && processID > 0)){
            List<Object[]> risks = riskRepository.getAllRiskByDescriptionAndNumber(riskDescription, riskNumber, riskCategory, processID, circularID, subProcessID, regulationID, pageable);
            return risks.stream().map(riskControlLists -> {
                RiskResponseDto riskResponseDto = getRiskResponseDto(riskControlLists);
                riskResponseDto.setCircularID(ComplisutraUtil.optInt.apply(riskControlLists[16]));
                riskResponseDto.setCircularName(ComplisutraUtil.optString.apply(riskControlLists[17]));
                riskResponseDto.setRegulationID(ComplisutraUtil.optInt.apply(riskControlLists[18]));
                riskResponseDto.setRegulationDescription(ComplisutraUtil.optString.apply(riskControlLists[19]));
                riskResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(riskControlLists[20]));
                riskResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(riskControlLists[21]));
                return riskResponseDto;
            }).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @Override
    public List<RiskResponseDto> findAllRiskForReference(String riskDescription, String riskNumber,String referenceType, Integer referenceID) throws ComplisutraException {
        List<RiskResponseDto> list = new ArrayList<>();
        List<Object[]>riskMapping =null;

        if (referenceType != null && !referenceType.isEmpty() && referenceID != null) {
            if (referenceType.equals("PROCESS")) {
                riskMapping = riskMappingRepository.findRiskMappingByRiskIDAndProcessID(referenceID,riskDescription,riskNumber);
                for (Object[] riskArr : riskMapping) {
                    RiskResponseDto riskResponseDto = new RiskResponseDto();
                    riskResponseDto.setRiskID(ComplisutraUtil.optInt.apply(riskArr[0]));
                    riskResponseDto.setProcessID(ComplisutraUtil.optInt.apply(riskArr[1]));
                    riskResponseDto.setProcessName(ComplisutraUtil.optString.apply(riskArr[2]));
                    riskResponseDto.setSubProcessID(ComplisutraUtil.optInt.apply(riskArr[3]));
                    riskResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(riskArr[4]));
                    getRiskDetails(riskArr, riskResponseDto);
                    list.add(riskResponseDto);
                }
            }else if (referenceType.equals("CIRCULAR")){
                riskMapping = riskMappingRepository.findRiskMappingByRiskIDAndCircularID(referenceID,riskDescription,riskNumber);
                for (Object[] riskArr : riskMapping) {
                    RiskResponseDto riskResponseDto = new RiskResponseDto();
                    riskResponseDto.setRiskID(ComplisutraUtil.optInt.apply(riskArr[0]));
                    riskResponseDto.setCircularID(ComplisutraUtil.optInt.apply(riskArr[1]));
                    riskResponseDto.setCircularName(ComplisutraUtil.optString.apply(riskArr[2]));
                    riskResponseDto.setRegulationID(ComplisutraUtil.optInt.apply(riskArr[3]));
                    riskResponseDto.setRegulationDescription(ComplisutraUtil.optString.apply(riskArr[4]));
                    getRiskDetails(riskArr, riskResponseDto);
                    list.add(riskResponseDto);
                }
            }
        }
        return list;
    }

    @Override
    public List<RiskResponseDto> fetchProcessCircularRisk(Integer riskID,String referenceType, Integer referenceID) throws ComplisutraException {
        List<Object[]> getProcessesByRiskID = null;
        if (referenceType != null && !referenceType.isEmpty() && referenceID != null) {
            if (referenceType.equals("PROCESS")) {
                getProcessesByRiskID = riskRepository.findByRiskIDAnProcessID(riskID, referenceID);
                return getProcessesByRiskID.stream().map(riskControlLists -> {
                    RiskResponseDto riskResponseDto = new RiskResponseDto();
                    riskResponseDto.setRiskID(ComplisutraUtil.optInt.apply(riskControlLists[0]));
                    riskResponseDto.setProcessID(ComplisutraUtil.optInt.apply(riskControlLists[1]));
                    riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(riskControlLists[2]));
                    riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(riskControlLists[3]));
                    riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(riskControlLists[4]));
                    riskResponseDto.setFrequency(ComplisutraUtil.optString.apply(riskControlLists[5]));
                    riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(riskControlLists[6]));
                    riskResponseDto.setProcessName(ComplisutraUtil.optString.apply(riskControlLists[7]));
                    riskResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(riskControlLists[8]));
                    return riskResponseDto;
                }).collect(Collectors.toList());
            } else if (referenceType.equals("CIRCULAR")) {
                getProcessesByRiskID = riskRepository.findByRiskIDAndCircularID(riskID, referenceID);
                return getProcessesByRiskID.stream().map(riskControlLists -> {
                    RiskResponseDto riskResponseDto = new RiskResponseDto();
                    riskResponseDto.setRiskID(ComplisutraUtil.optInt.apply(riskControlLists[0]));
                    riskResponseDto.setCircularID(ComplisutraUtil.optInt.apply(riskControlLists[1]));
                    riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(riskControlLists[2]));
                    riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(riskControlLists[3]));
                    riskResponseDto.setFrequency(ComplisutraUtil.optString.apply(riskControlLists[4]));
                    riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(riskControlLists[5]));
                    riskResponseDto.setCircularName(ComplisutraUtil.optString.apply(riskControlLists[6]));
                    riskResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(riskControlLists[7]));
                    riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(riskControlLists[8]));
                    return riskResponseDto;
                }).collect(Collectors.toList());
            }
        }
         return Collections.emptyList();
    }

    @Override
    public List<RiskResponseDto> fetchProcessAndCircularByRiskID(Integer riskID, Integer processID, Integer subProcessID, Integer circularID,
                                                                 Integer regulationID, Integer organisationID, String riskCategory) throws ComplisutraException {

        List<Object[]> getProcessesAndCircularByRiskID = null;
        if(StringUtils.equals(riskCategory, "Compliance Risk")){
            getProcessesAndCircularByRiskID  = riskRepository.findCircularByRiskID(riskID,circularID,regulationID, organisationID);
        }else{
            getProcessesAndCircularByRiskID  = riskRepository.findProcessByRiskID(riskID,processID,subProcessID,organisationID);
        }

        return getProcessesAndCircularByRiskID.stream().map(riskControlLists -> {
            RiskResponseDto riskResponseDto = populateRiskResponseDto(riskControlLists);
            riskResponseDto.setProcessName(ComplisutraUtil.optString.apply(riskControlLists[18]));
            if(StringUtils.equals(riskCategory, "Compliance Risk")){
                riskResponseDto.setCircularID(ComplisutraUtil.optInt.apply(riskControlLists[16]));
                riskResponseDto.setCircularName(ComplisutraUtil.optString.apply(riskControlLists[17]));
                riskResponseDto.setRegulationID(ComplisutraUtil.optInt.apply(riskControlLists[18]));
                riskResponseDto.setRegulationDescription(ComplisutraUtil.optString.apply(riskControlLists[19]));
            }else{
                riskResponseDto.setProcessID(ComplisutraUtil.optInt.apply(riskControlLists[16]));
                riskResponseDto.setProcessName(ComplisutraUtil.optString.apply(riskControlLists[17]));
                riskResponseDto.setSubProcessID(ComplisutraUtil.optInt.apply(riskControlLists[18]));
                riskResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(riskControlLists[19]));

            }
            riskResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(riskControlLists[20]));
            return riskResponseDto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<RiskResponseDto> fetchAllIssueRisk(Integer riskID,String referenceType) throws ComplisutraException {
        List<Object[]>riskMapping = null;
        if (referenceType != null && !referenceType.isEmpty() && referenceType.equalsIgnoreCase("Compliance Risk")) {
            riskMapping = riskMappingRepository.findByRegulationRiskID(riskID);
            return riskMapping.stream().map(risks -> {
            RiskResponseDto riskResponseDto = new RiskResponseDto();
            riskResponseDto.setRegulationID(ComplisutraUtil.optInt.apply(risks[0]));
            riskResponseDto.setRegulationDescription(ComplisutraUtil.optString.apply(risks[1]));
            riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(risks[2]));
            riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(risks[3]));
            riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(risks[4]));
            riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(risks[5]));
            riskResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(risks[6]));
            riskResponseDto.setCircularID(ComplisutraUtil.optInt.apply(risks[7]));
            return riskResponseDto;
        }).collect(Collectors.toList());
//    } else if (referenceType != null && !referenceType.isEmpty() && referenceType.equalsIgnoreCase("Financial Reporting Risk")) {
//          riskMapping=  riskMappingRepository.findSubProcessByRiskID(riskID);
//            return riskMapping.stream().map(risks -> {
//                RiskResponseDto riskResponseDto = new RiskResponseDto();
//                riskResponseDto.setSubProcessID(ComplisutraUtil.optInt.apply(risks[0]));
//                riskResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(risks[1]));
//                riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(risks[2]));
//                riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(risks[3]));
//                riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(risks[4]));
//                riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(risks[5]));
//                riskResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(risks[6]));
//                riskResponseDto.setProcessID(ComplisutraUtil.optInt.apply(risks[7]));
//                return riskResponseDto;
//            }).collect(Collectors.toList());
        } else if (referenceType != null && !referenceType.isEmpty() && referenceType.equalsIgnoreCase("Operational Risk")) {
            riskMapping=  riskMappingRepository.findSubProcessAndRegulationByRiskID(riskID);
            return riskMapping.stream().map(risks -> {
                RiskResponseDto riskResponseDto = new RiskResponseDto();
                riskResponseDto.setSubProcessID(ComplisutraUtil.optInt.apply(risks[0]));
                riskResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(risks[1]));
                riskResponseDto.setRegulationID(ComplisutraUtil.optInt.apply(risks[2]));
                riskResponseDto.setRegulationDescription(ComplisutraUtil.optString.apply(risks[3]));
                riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(risks[4]));
                riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(risks[5]));
                riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(risks[6]));
                riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(risks[7]));
                riskResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(risks[8]));
                riskResponseDto.setProcessID(ComplisutraUtil.optInt.apply(risks[9]));
                riskResponseDto.setCircularID(ComplisutraUtil.optInt.apply(risks[10]));
                return riskResponseDto;
            }).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private static RiskResponseDto getRiskResponseDto(Object[] riskControlLists) {
        RiskResponseDto riskResponseDto = new RiskResponseDto();
        riskResponseDto.setRiskID(ComplisutraUtil.optInt.apply(riskControlLists[0]));
        riskResponseDto.setProcessID(ComplisutraUtil.optInt.apply(riskControlLists[1]));
        riskResponseDto.setSubProcessID(ComplisutraUtil.optInt.apply(riskControlLists[2]));
        riskResponseDto.setLevel1BaselBusinessLine(ComplisutraUtil.optString.apply(riskControlLists[3]));
        riskResponseDto.setLevel2BaselBusinessLine(ComplisutraUtil.optString.apply(riskControlLists[4]));
        riskResponseDto.setLevel1EventCategory(ComplisutraUtil.optString.apply(riskControlLists[5]));
        riskResponseDto.setLevel2EventCategory(ComplisutraUtil.optString.apply(riskControlLists[6]));
        riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(riskControlLists[7]));
        riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(riskControlLists[8]));
        riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(riskControlLists[9]));
        riskResponseDto.setFrequency(ComplisutraUtil.optString.apply(riskControlLists[10]));
        riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(riskControlLists[11]));
        riskResponseDto.setRiskProbability(ComplisutraUtil.optString.apply(riskControlLists[13]));
        riskResponseDto.setRiskSeverity(ComplisutraUtil.optString.apply(riskControlLists[14]));
        riskResponseDto.setProcessName(ComplisutraUtil.optString.apply(riskControlLists[15]));
        return riskResponseDto;
    }

    private static RiskResponseDto populateRiskResponseDto(Object[] riskControlLists) {
        RiskResponseDto riskResponseDto = new RiskResponseDto();
        riskResponseDto.setRiskID(ComplisutraUtil.optInt.apply(riskControlLists[0]));
        riskResponseDto.setLevel1BaselBusinessLine(ComplisutraUtil.optString.apply(riskControlLists[1]));
        riskResponseDto.setLevel2BaselBusinessLine(ComplisutraUtil.optString.apply(riskControlLists[2]));
        riskResponseDto.setLevel1EventCategory(ComplisutraUtil.optString.apply(riskControlLists[3]));
        riskResponseDto.setLevel2EventCategory(ComplisutraUtil.optString.apply(riskControlLists[4]));
        riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(riskControlLists[5]));
        riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(riskControlLists[6]));
        riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(riskControlLists[7]));
        riskResponseDto.setFrequency(ComplisutraUtil.optString.apply(riskControlLists[8]));
        riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(riskControlLists[9]));
        riskResponseDto.setRiskProbability(ComplisutraUtil.optString.apply(riskControlLists[11]));
        riskResponseDto.setRiskSeverity(ComplisutraUtil.optString.apply(riskControlLists[12]));
        return riskResponseDto;
    }

    private  void getRiskDetails(Object[] riskArr, RiskResponseDto riskResponseDto) {
        riskResponseDto.setLevel1BaselBusinessLine(ComplisutraUtil.optString.apply(riskArr[5]));
        riskResponseDto.setLevel2BaselBusinessLine(ComplisutraUtil.optString.apply(riskArr[6]));
        riskResponseDto.setLevel1EventCategory(ComplisutraUtil.optString.apply(riskArr[7]));
        riskResponseDto.setLevel2EventCategory(ComplisutraUtil.optString.apply(riskArr[8]));
        riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(riskArr[9]));
        riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(riskArr[10]));
        riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(riskArr[11]));
        riskResponseDto.setFrequency(ComplisutraUtil.optString.apply(riskArr[12]));
        riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(riskArr[13]));
        riskResponseDto.setCreatedAt(ComplisutraUtil.convertDate.apply(riskArr[14]));
        riskResponseDto.setCreatedBy(ComplisutraUtil.optString.apply(riskArr[15]));
        riskResponseDto.setUpdatedBy(ComplisutraUtil.optString.apply(riskArr[16]));
        riskResponseDto.setUpdatedAt(ComplisutraUtil.convertDate.apply(riskArr[17]));
        riskResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(riskArr[18]));
    }



    @Override
    public boolean inActiveRisk(int riskID) throws ComplisutraException {
        Risk risk = riskRepository.findById(riskID).orElseThrow(
                () -> new ResourceNotFoundException("RIsk", "riskID", riskID+"")
        );
        risk.setActive(Boolean.FALSE);
        riskRepository.save(risk);
        return true;
    }

    public boolean inActiveRiskMapping(Integer riskID, String referenceType, Integer referenceID,Integer childReferenceID) throws ComplisutraException {
        if (referenceType != null && !referenceType.isEmpty() && referenceID != null) {
            if (referenceType.equals("PROCESS")) {
                RiskMapping riskMapping = riskMappingRepository.findRiskByRiskIDAndProcessID(riskID, referenceID,childReferenceID);
                List<RiskControlMapping> riskControlMappings = riskControlMappingRepository.findByRiskMappingIDAndIsActive(riskMapping.getRiskMappingID(),true);
                if (riskControlMappings!=null && riskControlMappings.size()>0){
                        throw new ComplisutraException("First deactivate control for risk "
                        );
                }
                riskMapping.setActive(false);
                riskMappingRepository.save(riskMapping);
            } else if (referenceType.equals("CIRCULAR")) {
                RiskMapping riskMapping = riskMappingRepository.findRiskByRiskIDAndCircularID(riskID, referenceID,childReferenceID);
                List<RiskControlMapping> riskControlMappings = riskControlMappingRepository.findByRiskMappingIDAndIsActive(riskMapping.getRiskMappingID(),true);
                if (riskControlMappings!=null && riskControlMappings.size()>0){
                    throw new ComplisutraException("First deactivate control for risk "
                    );
                }
                riskMapping.setActive(false);
                riskMappingRepository.save(riskMapping);
            }
        }
        return true;
    }
    
    @Override
    public Optional fetchRiskMapingId(Integer riskId, Integer regulationId) throws ComplisutraException {
		Optional<RiskMapping> riskMap = riskMappingRepository.findRiskByRiskIDAndregulationID(riskId,regulationId);
		return riskMap;
    }
}
