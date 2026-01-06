package com.complisutra.OrganizationEntity.rest;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.complisutra.OrganizationEntity.app.services.OrgEntityService;
import com.complisutra.OrganizationEntity.app.services.model.DumpOrgDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgCircularSummaryDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityCircularDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityResDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgObligationDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgObligationResponseDto;
import com.complisutra.OrganizationEntity.app.services.model.ParentOrgEntityDto;
import com.complisutra.OrganizationEntity.app.services.model.ParentOrgEntityResponseDto;
import com.complisutra.circularentity.app.services.model.EntityCircularDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.sendgrid.Response;

import io.lettuce.core.dynamic.annotation.Param;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
@EnableMethodSecurity

@RestController
public class OrgEntityCircularsRest implements IOrgEntityCircularsRest{
	
	@Autowired
	private OrgEntityService orgEntityService;
	
	

	@Override
	public ResponseEntity<ComplisutraApiResponse> CreateOrgCircular(@Valid OrgEntityCircularDto orgEntityCircularDto) throws ComplisutraException {
		OrgEntityCircularDto option = orgEntityService.CreateOrgCircular(orgEntityCircularDto);
		return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Organisation Circular is Created!!")
                        .data(option)
                        .build());
	}
	
	@Override
	public ResponseEntity<ComplisutraApiResponse> DumpCircular(int orgId,int yearId) throws ComplisutraException {
		List<DumpOrgDto> option = orgEntityService.DumpCircular(orgId,yearId);
		return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Organisation Circular is Created!!")
                        .data(option)
                        .build());
		
	}
	
	@Override
	public ResponseEntity<ComplisutraApiResponse> UpdateOrgCircular(@RequestParam("id") int id,@RequestBody(required = false) OrgEntityCircularDto orgEntityCircularDto,
	        @RequestParam(required = false) Integer updateMainCircularOnly) throws ComplisutraException {
		System.out.println("hhhhhhhhhhhhhhhhh"+ id + orgEntityCircularDto + updateMainCircularOnly);
	    OrgEntityCircularDto updatedCircular = orgEntityService.UpdateOrgCircular(id, orgEntityCircularDto,updateMainCircularOnly);

	    return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	            .body(ComplisutraApiResponse.builder()
	                    .success(Boolean.TRUE)
	                    .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	                    .message("Organisation Circular updated successfully")
	                    .data(updatedCircular)
	                    .build());
	}

	
	@Override
	public ResponseEntity<ComplisutraApiResponse> GetOrgCircularById(Integer id,Integer yearId,Integer orgId,Integer mainCircular) throws ComplisutraException {
	    // Call the service to get the OrgEntityCircularDto by id
	    OrgCircularSummaryDto option = orgEntityService.GetOrgCircularById(id,yearId,orgId,mainCircular);
	    
	    // Return the response wrapped in ComplisutraApiResponse
	    return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	            .body(ComplisutraApiResponse.builder()
	                    .success(Boolean.TRUE)
	                    .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	                    .message("Organisation Circular fetched successfully")
	                    .data(option)
	                    .build());
	}


	@Override
	public ResponseEntity<ComplisutraApiResponse> CreateOrgObligation(@Valid OrgObligationDto orgObligationDto) throws ComplisutraException {
		
	  OrgObligationDto obligations = orgEntityService.CreateOrgObligation(orgObligationDto);

	    return ResponseEntity.ok(
	            ComplisutraApiResponse.builder()
	                    .success(Boolean.TRUE)
	                    .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	                    .message("Created obligation.")
	                    .data(obligations)
	                    .build()
	    );
	}
	
	@Override
	public ResponseEntity<ComplisutraApiResponse> GetOrgObligationsByCriteria(Integer circularId, String obligationTitle, Integer obligationId) throws ComplisutraException {
	    // Fetch obligations based on criteria
	    List<OrgObligationResponseDto> obligations = orgEntityService.GetOrgObligationsByCriteria(circularId, obligationTitle,obligationId);

	    return ResponseEntity.ok(
	            ComplisutraApiResponse.builder()
	                    .success(Boolean.TRUE)
	                    .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	                    .message("Fetched obligations based on provided criteria.")
	                    .data(obligations)
	                    .build()
	    );
	}

	@Override
	public ResponseEntity<ComplisutraApiResponse> UpdateOrgObligation(@Valid OrgObligationDto orgObligationDto) throws ComplisutraException {
	    // Call the service to update the obligation
	    OrgObligationDto updatedObligation = orgEntityService.UpdateOrgObligation(orgObligationDto);

	    return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	            .body(ComplisutraApiResponse.builder()
	                    .success(Boolean.TRUE)
	                    .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	                    .message("Organisation Obligation is Updated!!")
	                    .data(updatedObligation)
	                    .build());
	}
	
	@Override
	public ResponseEntity checkCompltedCircular(Integer id) throws ComplisutraException {
	    boolean isCompleted = orgEntityService.checkCircularStatus(id); // Replace with actual logic
	    return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	            .body(ComplisutraApiResponse.builder()
	                    .success(Boolean.TRUE)
	                    .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	                    .message("Organisation Obligation is Updated!!")
	                    .data(isCompleted)
	                    .build());
	}
	
	
	
    @Override
    public ResponseEntity<ComplisutraApiResponse> addEntitiesToParentOrg(@Valid @RequestBody ParentOrgEntityDto parentOrgEntityDto)
            throws ComplisutraException {
        List<ParentOrgEntityDto> savedEntities = orgEntityService.addEntitiesToParentOrg(parentOrgEntityDto);

        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Entities added to parent organization successfully.")
                        .data(savedEntities)
                        .build());
    }

  
    @Override
    public ResponseEntity<ComplisutraApiResponse> getEntitiesByParentOrg(@PathVariable Integer parentOrgId)
            throws ComplisutraException {
        List<ParentOrgEntityResponseDto> entities = orgEntityService.getEntitiesByParentOrg(parentOrgId);

        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Entities fetched successfully.")
                        .data(entities)
                        .build());
    }
    
    
    @Override
    public ResponseEntity<ComplisutraApiResponse> createOrgEntities(@Valid @RequestBody List<OrgEntityDto> orgEntityDtos)
            throws ComplisutraException {
        List<OrgEntityDto> savedEntities = orgEntityService.createOrgEntities(orgEntityDtos);

        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Entities added to organization successfully.")
                        .data(savedEntities)
                        .build());
    }


   
    @Override
    public ResponseEntity<ComplisutraApiResponse> getOrgEntitiesByOrgId(@PathVariable Integer orgId)
            throws ComplisutraException {
        List<OrgEntityResDto> entities = orgEntityService.getOrgEntitiesByOrgId(orgId);

        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Entities fetched successfully.")
                        .data(entities)
                        .build());
    }
    
    @Override
    public ResponseEntity<ComplisutraApiResponse> addOrUpdateEntitiesToParentOrg(@Valid @RequestBody ParentOrgEntityDto parentOrgEntityDto)
            throws ComplisutraException {
        List<ParentOrgEntityDto> savedEntities = orgEntityService.addOrUpdateEntitiesToParentOrg(parentOrgEntityDto);

        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Entities added to parent organization successfully.")
                        .data(savedEntities)
                        .build());
    }
    
//    addOrUpdateEntitiesToParentOrg
    
    
    @Override
    public ResponseEntity<ComplisutraApiResponse> createOrUpdateOrgEntities(@Valid @RequestBody List<OrgEntityDto> orgEntityDtos)
            throws ComplisutraException {

        List<OrgEntityDto> savedEntities = orgEntityService.createOrUpdateOrgEntities(orgEntityDtos);

        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Entities added to organization successfully.")
                        .data(savedEntities)
                        .build());
    }
    
//    createOrUpdateOrgEntities

    
	
}
