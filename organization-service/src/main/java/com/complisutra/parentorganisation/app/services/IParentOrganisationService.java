package com.complisutra.parentorganisation.app.services;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.parentorganisation.app.services.model.ParentOrganisationDto;

import java.util.List;

/**
 * @author payal bopche
 */

public interface IParentOrganisationService {

    /**
     * @param parentOrganisationDto - OrganizationDto Object
     * @return
     * @throws ComplisutraException
     */
    ParentOrganisationDto createParentOrganization(ParentOrganisationDto parentOrganisationDto) throws ComplisutraException;
    ParentOrganisationDto updateParentOrganization(ParentOrganisationDto parentOrganisationDto) throws ComplisutraException;

    /**
     * @param organizationName - Input organizationName for filter
     * @return - Organization details based on given parameters
     * @throws ComplisutraException
     */
    List<ParentOrganisationDto> findAllOrganization(Integer pageNo, Integer pageSize,String organizationName) throws ComplisutraException;

    /**
     * @param organizationID - input organizationID
     * @return Organization details based on given organizationID
     * @throws ComplisutraException
     */
    ParentOrganisationDto findOrganizationById(int organizationID) throws ComplisutraException;

    /**
     * @param parentOrganisationID - input parentOrganisationID
     * @throws ComplisutraException
     */
    boolean inActiveOrganization(int parentOrganisationID) throws ComplisutraException;

}
