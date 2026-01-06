package com.complisutra.regulation.app.service;

import com.complisutra.circular.app.service.model.RegulationDto;
import com.complisutra.common.exception.ComplisutraException;

import java.util.List;

public interface IRegulationService {


    /**
     * @param regulationDto -List of RegulationDto Object
     * @return
     * @throws ComplisutraException
     */
    List<RegulationDto> createRegulation(List<RegulationDto> regulationDto, int circularId) throws ComplisutraException;


    /**
     * @param circularID - Input circularID for filter
     * @return Regulation Details based on  given parameter
     * @throws ComplisutraException
     */
    List<RegulationDto> findAllRegulationByCircularID(int circularID) throws ComplisutraException;

    /**
     * @param circularID - Input circularID for filter
     * @return inactive Regulation based on given parameter
     * @throws ComplisutraException
     */
    public int inactiveRegulationByCircularId(int circularID);
}
