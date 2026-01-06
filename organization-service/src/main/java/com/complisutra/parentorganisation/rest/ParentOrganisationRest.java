package com.complisutra.parentorganisation.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.parentorganisation.app.services.model.ParentOrganisationDto;
import com.complisutra.parentorganisation.app.services.ParentOrganisationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
/**
 * @author payal bopche
 */

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
@EnableMethodSecurity
public class ParentOrganisationRest implements IParentOrganisationRest {

    @Autowired
    private ParentOrganisationService organizationService;

    /**
     * @param parentOrganisationDto
     * @return
     * @throws ComplisutraException
     */
    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN')")
    public ResponseEntity<ComplisutraApiResponse> createParentOrganization(ParentOrganisationDto parentOrganisationDto) throws ComplisutraException {
        organizationService.createParentOrganization(parentOrganisationDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                        .message("Parent Organisation is Created!!")
                        .data(parentOrganisationDto)
                        .build());

    }

    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN')")
    public ResponseEntity<ComplisutraApiResponse> updateParentOrganization(ParentOrganisationDto parentOrganisationDto) throws ComplisutraException {
        organizationService.updateParentOrganization(parentOrganisationDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                        .message("Parent Organisation is Updated!!")
                        .data(parentOrganisationDto)
                        .build());

    }

    /**
     * @param organizationID
     * @return
     * @throws ComplisutraException
     */
    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','DEFAULT_USER')")
    public ResponseEntity<ComplisutraApiResponse> fetchOrganizationDetails(int organizationID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(organizationService.findOrganizationById(organizationID))
                        .build());
    }

    /**
     * @param organizationName
     * @return
     * @throws ComplisutraException
     */
    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN', 'DEFAULT_USER')")
    public ResponseEntity<ComplisutraApiResponse> fetchOrganizations(Integer pageNo, Integer pageSize,String organizationName) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(organizationService.findAllOrganization(pageNo,pageSize,organizationName))
                        .build());
    }

    /**
     * @param organizationID
     * @return
     * @throws ComplisutraException
     */
    @Override
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN')")
    public ResponseEntity<ComplisutraApiResponse> inActiveOrganization(int organizationID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Parent Organisation is  In-Active")
                        .data(organizationService.inActiveOrganization(organizationID))
                        .build());
    }
}
