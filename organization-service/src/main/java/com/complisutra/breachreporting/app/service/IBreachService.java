package com.complisutra.breachreporting.app.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.breachreporting.app.service.model.ActionDto;
import com.complisutra.breachreporting.app.service.model.BreachRequestDto;
import com.complisutra.breachreporting.app.service.model.BreachResponseDto;
import com.complisutra.breachreporting.app.service.model.BreachStatusResponse;

import java.util.List;

public interface IBreachService {
    BreachResponseDto createBreach(BreachRequestDto issueRequestDto) throws ComplisutraException;
    BreachResponseDto updateBreach(BreachRequestDto issueRequestDto) throws ComplisutraException;
    BreachResponseDto findBreachById(int breachID) throws ComplisutraException;
    BreachStatusResponse findAllBreach(Integer pageNo, Integer pageSize, String[] status, String breachNumber, Integer organisationID, String orgType) throws ComplisutraException;
    boolean inActiveBreach(int breachID) throws ComplisutraException ;
    ActionDto createAction(ActionDto actionDto) throws ComplisutraException;
    ActionDto updateAction(ActionDto actionDto) throws ComplisutraException;
    List<ActionDto> findActionByBreachId(int breachID) throws ComplisutraException;
    boolean inActiveAction(int actionID) throws ComplisutraException ;


}
