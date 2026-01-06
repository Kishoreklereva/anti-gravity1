package com.complisutra.assessment.scenario.rest;

import com.complisutra.assessment.scenario.app.service.ScenarioService;
import com.complisutra.assessment.scenario.app.service.model.requestDto.ScenarioDto;
import com.complisutra.assessment.selfcertification.app.services.SelfCertificationService;
import com.complisutra.assessment.selfcertification.app.services.model.requestDto.SelfCertificationMatrixReqDto;
import com.complisutra.assessment.selfcertification.rest.ISelfCertificationRest;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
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
public class ScenarioAssessment implements IScenarioAssessment {
    @Autowired
    private ScenarioService scenarioService;

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCENARIO_CREATOR')")
    public ResponseEntity<ComplisutraApiResponse> createScenario(ScenarioDto scenarioDto) throws ComplisutraException {
            scenarioService.createScenario(scenarioDto);
            return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                    .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                            .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                            .message("Scenario is Created!!")
                            .data(scenarioDto)
                            .build());
        }
    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCENARIO_CREATOR','SCENARIO_ACCEPTOR','SCENARIO_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> updateScenario(ScenarioDto scenarioDto) throws ComplisutraException {
        scenarioService.updateScenario(scenarioDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Scenario is Updated!!")
                        .data(scenarioDto)
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCENARIO_CREATOR','SCENARIO_ACCEPTOR','SCENARIO_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchScenarioByID(int scenarioID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(scenarioService.getByScenarioID(scenarioID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCENARIO_CREATOR','SCENARIO_ACCEPTOR','SCENARIO_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> fetchAllScenario(Integer pageNo, Integer pageSize, String status, String scenarioSerialNo, Integer organisationID) throws ComplisutraException {
     return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(scenarioService.findAllScenario(pageNo, pageSize, status.split(","),scenarioSerialNo,organisationID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCENARIO_CREATOR','SCENARIO_ACCEPTOR','SCENARIO_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> inActiveScenario(int scenarioID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .message("Scenario is In-Active")
                        .httpStatus(HttpStatus.OK)
                        .data(scenarioService.inActiveScenario(scenarioID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCENARIO_CREATOR','SCENARIO_ACCEPTOR','SCENARIO_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> regressionModelResult(Integer scenarioID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(scenarioService.regressionModelResult(scenarioID))
                        .build());
    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','SCENARIO_CREATOR','SCENARIO_ACCEPTOR','SCENARIO_APPROVER')")
    public ResponseEntity<ComplisutraApiResponse> nonStatisticalResult(Integer scenarioID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(scenarioService.nonStatisticalAnalysisResult(scenarioID))
                        .build());
    }
}
