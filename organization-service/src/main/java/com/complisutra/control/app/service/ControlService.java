package com.complisutra.control.app.service;

import com.complisutra.OrganizationEntity.app.services.model.OrgObligationDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.control.app.domain.entity.Control;
import com.complisutra.control.app.domain.entity.RiskControlMapping;
import com.complisutra.control.app.domain.repository.ControlRepository;
import com.complisutra.control.app.domain.repository.RiskControlMappingRepository;
import com.complisutra.control.app.service.model.ControlDto;
import com.complisutra.control.app.service.model.ControlResponseDto;
import com.complisutra.control.app.service.model.RiskControlMappingResponseDto;

import com.complisutra.groupcircular.app.service.model.GroupCircularResponseDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.complisutra.common.constants.TokenConstant.CONTROL;

@Service
public class ControlService implements IControlService {

    @Autowired
    private ControlRepository controlRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RiskControlMappingRepository riskControlMappingRepository;
    @Override
    public ControlDto createControl(ControlDto controlDto) throws ComplisutraException {

    	Optional<Control> existingControl = controlRepository.findByControlDescriptionAndIsActive(controlDto.getControlDescription(), true);

        if (existingControl.isPresent()) {
            throw new ComplisutraException("Control already registered with given name: " + controlDto.getControlDescription());
        }

        Control control = new Control();
        ClazzAssembler.dtoToEntityMapping(controlDto, control);

        control.setControlId(0);
        control.setActive(Boolean.TRUE);
        String serialNo = tokenService.generateToken(CONTROL,0).getToken();
        control.setControlNumber(serialNo);

        controlRepository.save(control);
        
	    ControlDto result = new ControlDto();

        ClazzAssembler.persistenceObjToDto(control, result);

        return result;
    }

    @Override
    public void riskControlMapping(int riskMappingID, int controlID) throws ComplisutraException {
        List<RiskControlMapping> existingRiskControlMappings = riskControlMappingRepository.findRiskControlMappingByRiskMappingIDAndControlID(riskMappingID,controlID);
        if (existingRiskControlMappings.size()>0) {
            throw new ComplisutraException("RiskControlMapping already exists for riskMappingID " + riskMappingID +", controlID " + controlID );
        }
        System.out.println("jjjjjjjjjjjjjjj");
        if (existingRiskControlMappings.isEmpty()){
            RiskControlMapping riskControlMapping = new RiskControlMapping();
            riskControlMapping.setControlID(controlID);
            riskControlMapping.setRiskMappingID(riskMappingID);
            riskControlMapping.setActive(Boolean.TRUE);
            riskControlMappingRepository.save(riskControlMapping);
        }
    }

    @Override
    public List<ControlResponseDto> findAllControlsForProcess(Integer referenceID,String referenceType) throws ComplisutraException {
        List<Object[]> controlList = new ArrayList<>();
        if (referenceType != null && !referenceType.isEmpty() && referenceID != null) {
            if (referenceType.equalsIgnoreCase("PROCESS")) {
                controlList = controlRepository.getControlForProcess(referenceID);
            } else if (referenceType.equalsIgnoreCase("CIRCULAR")) {
                controlList = controlRepository.getControlForCircular(referenceID);
            }
        }
        if (!controlList.isEmpty()) {
            return controlList.stream().map(controlArr -> {
                ControlResponseDto controlResponseDto = new ControlResponseDto();
                controlResponseDto.setControlID(ComplisutraUtil.optInt.apply(controlArr[0]));
                controlResponseDto.setControlDescription(ComplisutraUtil.optString.apply(controlArr[1]));
                controlResponseDto.setControlOwner(ComplisutraUtil.optString.apply(controlArr[2]));
                controlResponseDto.setControlFrequency(ComplisutraUtil.optString.apply(controlArr[3]));
                controlResponseDto.setLevelOfReview(ComplisutraUtil.optString.apply(controlArr[4]));
                controlResponseDto.setLevelOfAutomation(ComplisutraUtil.optString.apply(controlArr[5]));
                controlResponseDto.setControlNumber(ComplisutraUtil.optString.apply(controlArr[6]));
                controlResponseDto.setCosoComponent(ComplisutraUtil.optString.apply(controlArr[7]));
                controlResponseDto.setLevelOfDetection(ComplisutraUtil.optString.apply(controlArr[8]));
                controlResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(controlArr[9]));
                controlResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(controlArr[10]));
//                controlResponseDto.setControlCategory(ComplisutraUtil.optString.apply(controlArr[11]));
                return controlResponseDto;
            }).collect(Collectors.toList());
        }else {
            return Collections.emptyList();
        }
    }

    @Override
    public ControlResponseDto updateControl(ControlDto controlDto) throws ComplisutraException {
        Control control = controlRepository.findById(controlDto.getControlID())
                .orElseThrow(() -> new ResourceNotFoundException("Control", "controlID", controlDto.getControlID() + ""));

        ControlResponseDto controlResponseDto = new ControlResponseDto();
        ClazzAssembler.dtoToEntityMapping(controlDto, control);
        controlRepository.save(control);
        ClazzAssembler.persistenceObjToDto(control, controlResponseDto);
        return controlResponseDto;
    }


    @Override
    public ControlDto findControlById(int controlID) throws ComplisutraException {
        Control control = controlRepository.findById(controlID).orElseThrow(
                () -> new ResourceNotFoundException("Control", "ControlID", controlID + "")
        );
        return ClazzAssembler.entityToDtoMapping(control, new ControlDto());
    }

    @Override
    public List<ControlResponseDto> findAllControl(Integer pageNo, Integer pageSize,String controlDescription) throws ComplisutraException {
        Pageable pageable = null;
        if(pageSize!= null && pageSize.intValue() > 0){
            pageable = PageRequest.of(pageNo, pageSize);
        }
        List<Control> controls = controlRepository.findByIsActiveAndControlDescription(controlDescription,pageable);
        return controls.stream().map(control -> ClazzAssembler.entityToDtoMapping(control,new ControlResponseDto())).collect(Collectors.toList());
    }

    @Override
    public boolean inActiveControl(int controlID) throws ComplisutraException {
        Control control = controlRepository.findById(controlID).orElseThrow(
                () -> new ResourceNotFoundException("Control", "controlID", controlID + "")
        );
        control.setActive(Boolean.FALSE);
        controlRepository.save(control);
        return true;
    }

    @Override
    public List<RiskControlMappingResponseDto> getRiskControlDescription(Integer referenceID,String referenceType) throws ComplisutraException {
        List<Object[]> riskControlList = new ArrayList<>();
        if (referenceType != null && !referenceType.isEmpty() && referenceID != null) {
            if (referenceType.equalsIgnoreCase("PROCESS")) {
                riskControlList = controlRepository.getRiskControlDescription(referenceID);
            }else if (referenceType.equalsIgnoreCase("CIRCULAR")){
                riskControlList = controlRepository.getCircularRiskControlDescription(referenceID);
            }
        }
        return riskControlList.stream().map(riskControlLists->{
            RiskControlMappingResponseDto riskControlMappingResponseDto = new RiskControlMappingResponseDto();
            riskControlMappingResponseDto.setControlNumber(ComplisutraUtil.optString.apply(riskControlLists[0]));
            riskControlMappingResponseDto.setControlDescription(ComplisutraUtil.optString.apply(riskControlLists[1]));
            riskControlMappingResponseDto.setControlOwner(ComplisutraUtil.optString.apply(riskControlLists[2]));
            riskControlMappingResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(riskControlLists[3]));
            return riskControlMappingResponseDto;
        }).collect(Collectors.toList());
    }


    @Override
    public List<ControlResponseDto> fetchControlByRiskID(Integer riskID) throws ComplisutraException {
        List<Object[]> control = controlRepository.getControlForRiskId(riskID);
        return control.stream()
                .map(arr -> {
                    ControlResponseDto dto = new ControlResponseDto();
                    dto.setControlID(ComplisutraUtil.optInt.apply(arr[0]));
                    dto.setControlDescription(ComplisutraUtil.optString.apply(arr[1]));
                    dto.setControlOwner(ComplisutraUtil.optString.apply(arr[2]));
                    dto.setRiskDescription(ComplisutraUtil.optString.apply(arr[3]));
                    dto.setRiskMappingID(ComplisutraUtil.optInt.apply(arr[4]));
                    dto.setControlNumber(ComplisutraUtil.optString.apply(arr[6]));
                    return dto;

                })
                .collect(Collectors.toList());
    }

    @Override
    public boolean inActiveRiskControlMapping(Integer riskMappingID, Integer controlID) throws ComplisutraException {
        RiskControlMapping riskControlMapping = riskControlMappingRepository.findRiskControlByRiskMappingIDAndControlID(riskMappingID,controlID);
        riskControlMapping.setActive(Boolean.FALSE);
        riskControlMappingRepository.save(riskControlMapping);
        return true;
    }

}
