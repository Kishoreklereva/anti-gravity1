package com.complisutra.assessment.scenario.app.service;

import com.complisutra.assessment.scenario.app.service.model.requestDto.ScenarioDto;
import com.complisutra.assessment.scenario.app.service.model.responseDto.ScenarioResponseDto;
import com.complisutra.assessment.scenario.app.service.model.responseDto.ScenarioResultResponse;
import com.complisutra.assessment.scenario.app.service.model.responseDto.ScenarioStatusResponse;
import com.complisutra.common.exception.ComplisutraException;

import java.util.List;

public interface IScenarioService {
    ScenarioDto createScenario(ScenarioDto scenarioDto) throws ComplisutraException;

    ScenarioDto updateScenario(ScenarioDto scenarioDto) throws ComplisutraException;
    ScenarioResponseDto getByScenarioID(Integer scenarioID) throws ComplisutraException;
    ScenarioResultResponse regressionModelResult(Integer scenarioID) throws ComplisutraException;
    ScenarioResultResponse nonStatisticalAnalysisResult(Integer scenarioID) throws ComplisutraException;

    ScenarioStatusResponse findAllScenario(Integer pageNo, Integer pageSize, String [] status, String scenarioSerialNo, Integer organisationID) throws ComplisutraException;
    public boolean inActiveScenario(int scenarioID) throws ComplisutraException;


}
