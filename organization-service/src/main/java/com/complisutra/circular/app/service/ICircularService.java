package com.complisutra.circular.app.service;

import com.complisutra.circular.app.domain.entity.Circular;
import com.complisutra.circular.app.service.model.*;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.process.app.services.model.requestDto.ProcessDto;
import com.complisutra.process.app.services.model.responseDto.ProcessStatusResponse;
import com.complisutra.process.app.services.model.responseDto.ProcessSummaryResponseDto;
import org.springframework.data.domain.Page;

import java.util.List;


public interface ICircularService {
    /**
     * @param circularDto - CircularDto Object
     * @return
     * @throws ComplisutraException
     */
    CircularResponseDto createCircular(CircularDto circularDto) throws ComplisutraException;


    CircularResponseDto updateCircular(CircularDto circularDto) throws ComplisutraException;

    /**
     * @param circularID
     * @return Circular details based on given circularID
     * @throws ComplisutraException
     */
    CircularDtoVersionAndStatus findCircularById(int circularID) throws ComplisutraException;

    CircularStatusResponse fetchAllCircular(Integer pageNo, Integer pageSize, String[] status, String processSerialNo, String processName, String productName, String organisationName,Integer organisationID) throws ComplisutraException;

    CircularStatusResponse fetchValidatorCircular(Integer pageNo, Integer pageSize, String[] status, String processSerialNo, String processName, String productName, String organisationName,Integer organisationID) throws ComplisutraException;

    CircularResponseDto validateCircular(CircularDto circularDto) throws ComplisutraException;


    /**
     * @param circularID - Input CircularID
     * @throws ComplisutraException
     */
    boolean inActiveCircular(int circularID) throws ComplisutraException;

    /**
     * @param circularDto
     * @return
     * @throws ComplisutraException
     */
    CircularResponseDto modifyCircular(CircularDto circularDto) throws ComplisutraException;


    /**
     * @param circularID
     * @return
     * @throws ComplisutraException
     */
    CircularSummaryResponseDto getCircularSummary(Integer circularID) throws ComplisutraException;
    public List<CircularDto> findAllCircular(Integer groupCircularID) throws ComplisutraException;
    boolean inActiveRegulation(int regID) throws ComplisutraException;

}
