package com.complisutra.organisation.app.services;


import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.organisation.app.domain.entity.Organisation;
import com.complisutra.organisation.app.services.model.EnterpriseRiskDto;
import com.complisutra.organisation.app.services.model.OrganisationDto;
import com.complisutra.organisation.app.services.model.OrganisationResponseDto;

import java.util.List;

public interface IOrganisationService {

    /**
     *  @param organisationDto - OrganizationUnitDto Object
     * @return
     * @throws ComplisutraException
     */
    OrganisationDto createOrganizationUnit(OrganisationDto organisationDto) throws ComplisutraException;
    OrganisationResponseDto updateOrganizationUnit(OrganisationDto organisationDto) throws ComplisutraException;

    /**
     * Input organizationType for filter
     * @param organizationType based on given parameters
     * @return organizationType
     * @throws ComplisutraException
     */
    List<OrganisationDto> fetchOrganizationUnitType(String organizationType, String organisationName, String departmentName,Integer userID,Integer parentOrganisationID) throws ComplisutraException;


    /**
     * Get all organization unit with their relation
     * @return
     * @throws ComplisutraException
     */
    List<OrganisationResponseDto> fetchAllOrganizationUnit() throws ComplisutraException;
    List<OrganisationResponseDto> fetchCodeAndRegion(int organizationID) throws ComplisutraException;



    /**
     * @param organisationID
     * @return
     * @throws ComplisutraException
     */
    Organisation inActiveOrganizationUnit(int organisationID) throws ComplisutraException;

    EnterpriseRiskDto calculateEnterPriseRisk(Integer revenue,Integer expenditure,Integer marketShare,Integer technology,Integer peopleAndProcess,Integer legalAndRegulatory,
             Integer externalComplications,Integer marketAndReputation, int estimateOfChanceOnEnterpriseImpact) throws ComplisutraException;

}
