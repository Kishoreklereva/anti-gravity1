package com.complisutra.process.app.services;

import com.complisutra.circular.app.service.model.CircularDto;
import com.complisutra.circular.app.service.model.CircularResponseDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.process.app.services.model.requestDto.ProcessDto;
import com.complisutra.process.app.services.model.requestDto.ProcessDtoVersionAndStatus;
import com.complisutra.process.app.services.model.requestDto.SubProcessDto;
import com.complisutra.process.app.services.model.responseDto.*;

import java.util.List;

public interface IProcessService {

    ProcessDto createProcess(ProcessDto processDto) throws ComplisutraException;

    ProcessDto updateProcess(ProcessDto processDto) throws ComplisutraException;

    ProcessDtoVersionAndStatus findProcessByID(int processID) throws ComplisutraException;

    ProcessStatusResponse findAllProcess(Integer pageNo, Integer pageSize, String[] status, String processSerialNo, String processName, String productName, String organisationName,Integer organisationID) throws ComplisutraException;

    boolean inActiveProcess(int processID) throws ComplisutraException;
    ProcessStatusResponse findValidatorProcess(Integer pageNo, Integer pageSize, String[] status,String processSerialNo,String processName,String productName,String organisationName,Integer organisationID) throws ComplisutraException;

    ProcessDto validateProcess(ProcessDto processDto) throws ComplisutraException;

    ProcessDto modifyProcess(ProcessDto processDto) throws ComplisutraException;

    List<ConfigurationResponseDto> getConfigurableMaster(int parentID,String key,int organisationID) throws ComplisutraException;
    List<ProcessStatusCountResponseDto> getStatusCount() throws ComplisutraException;

    List<SubProcessDto> getSubProcess(Integer processID) throws ComplisutraException;
    ProcessNamesResponseDto getProcess(Integer processID) throws ComplisutraException;
    ProcessSummaryResponseDto getProcessSummary(Integer processID) throws ComplisutraException;

    List<CircularResponseDto> fetchCircular(Integer departmentID) throws ComplisutraException;

    boolean inActiveSubProcess(int subProcessID) throws ComplisutraException;


}
