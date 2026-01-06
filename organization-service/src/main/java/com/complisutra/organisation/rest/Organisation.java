package com.complisutra.organisation.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.organisation.app.services.OrganisationService;
import com.complisutra.organisation.app.services.model.OrganisationDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
public class Organisation implements IOrganisation {

    @Autowired
    OrganisationService organizationUnitService;

    /**
     * @param organisationDto
     * @return
     * @throws ComplisutraException
     */

    @Override
    public ResponseEntity<ComplisutraApiResponse> createOrganization(OrganisationDto organisationDto) throws ComplisutraException {
        organizationUnitService.createOrganizationUnit(organisationDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message(organisationDto.getOrganisationType() +" is Created !!")
                        .data(organisationDto)
                        .build());
    }


    @Override
    public ResponseEntity<ComplisutraApiResponse> updateOrganization(OrganisationDto organisationDto) throws ComplisutraException {
        organizationUnitService.updateOrganizationUnit(organisationDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                        .message(organisationDto.getOrganisationType() + " is Updated!!")
                        .data(organisationDto)
                        .build());
    }

    /**
     * @param organizationType
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchOrganizationUnitType(String organizationType, String organisationName, String departmentName, Integer userID, Integer parentOrganisationID) throws ComplisutraException {
    return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(organizationUnitService.fetchOrganizationUnitType(organizationType, organisationName,departmentName,userID,parentOrganisationID))
                        .build());
    }

    /**
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchAllOrganizationUnit() throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(organizationUnitService.fetchAllOrganizationUnit())
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchCodeAndRegion(int organizationID) throws ComplisutraException {
     return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(organizationUnitService.fetchCodeAndRegion(organizationID))
                        .build());
    }

    /**
     * @param organisationID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveOrganizationUnit(int organisationID) throws ComplisutraException {
        com.complisutra.organisation.app.domain.entity.Organisation organisation = organizationUnitService.inActiveOrganizationUnit(organisationID);
        return ResponseEntity.status(HttpStatus.OK)
                    .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                            .httpStatus(HttpStatus.OK)
                            .message(organisation.getOrganisationType() + " is In-Active")
                            .data(true)
                            .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchEnterpriseRisk(Integer revenue,Integer expenditure,Integer marketShare,Integer technology,Integer peopleAndProcess,Integer legalAndRegulatory,
                                                                      Integer externalComplications,Integer marketAndReputation, int estimateOfChanceOnEnterpriseImpact) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(organizationUnitService.calculateEnterPriseRisk(revenue,expenditure,marketShare,technology,peopleAndProcess,legalAndRegulatory,
                                externalComplications,marketAndReputation,estimateOfChanceOnEnterpriseImpact))
                        .build());
    }

}
