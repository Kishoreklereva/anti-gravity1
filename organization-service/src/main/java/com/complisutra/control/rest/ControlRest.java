package com.complisutra.control.rest;

import com.complisutra.OrganizationEntity.app.services.model.OrgEntityCircularDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.control.app.service.ControlService;
import com.complisutra.control.app.service.model.ControlDto;
import com.complisutra.control.app.service.model.ControlResponseDto;
import com.complisutra.groupcircular.app.service.model.GroupCircularDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
public class ControlRest implements IControlRest{
    @Autowired
    ControlService controlService;

    @Override
    public ResponseEntity<ComplisutraApiResponse> createControl(ControlDto controlDto) throws ComplisutraException {
        
		ControlDto option = controlService.createControl(controlDto);
		System.out.println("hhhhhhhhhhhh"+option);

        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Control is Created")
                        .data(option)
                        .build());
    }


    @Override
    public ResponseEntity<ComplisutraApiResponse> updateControl(ControlDto controlDto) throws ComplisutraException {
        controlService.updateControl(controlDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                        .message("Control is Updated")
                        .data(controlDto)
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchControlDetails(int controlID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(controlService.findControlById(controlID))
                        .build());
    }


    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchControls(Integer pageNo, Integer pageSize,String controlDescription) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(controlService.findAllControl(pageNo,pageSize,controlDescription))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveControl(int controlID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Control is In-Active")
                        .data(controlService.inActiveControl(controlID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> getRiskControlDescription(Integer  processID,String referenceType) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(controlService.getRiskControlDescription(processID,referenceType))
                        .build());
    }

/**
*
   * @param controlID
   * @return
 * @throws ComplisutraException
*/
    @Override
    public ResponseEntity<ComplisutraApiResponse> riskControlMapping(Integer riskMappingID, Integer controlID) throws ComplisutraException {
        controlService.riskControlMapping(riskMappingID,controlID);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data("controls are mapped with risk!!!")
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchControls(Integer referenceID, String referenceType) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(controlService.findAllControlsForProcess(referenceID,referenceType))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveRiskControlMapping(Integer riskMappingID, Integer controlID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Risk Control Mapping is In-Active")
                        .data(controlService.inActiveRiskControlMapping(riskMappingID,controlID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchControlByRiskID(Integer riskID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(controlService.fetchControlByRiskID(riskID))
                        .build());
    }
}
