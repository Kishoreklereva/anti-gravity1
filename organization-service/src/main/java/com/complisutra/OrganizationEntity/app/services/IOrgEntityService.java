package com.complisutra.OrganizationEntity.app.services;

import java.util.List;

import com.complisutra.OrganizationEntity.app.services.model.DumpOrgDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgCircularSummaryDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityCircularDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityResDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgObligationDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgObligationResponseDto;
import com.complisutra.OrganizationEntity.app.services.model.ParentOrgEntityDto;
import com.complisutra.OrganizationEntity.app.services.model.ParentOrgEntityResponseDto;
import com.complisutra.common.exception.ComplisutraException;

public interface IOrgEntityService {

	
	OrgEntityCircularDto CreateOrgCircular(OrgEntityCircularDto orgEntityCircularDto)throws ComplisutraException;
	
	OrgObligationDto CreateOrgObligation(OrgObligationDto obligationDto)throws ComplisutraException;

	OrgObligationDto UpdateOrgObligation(OrgObligationDto orgObligationDto) throws ComplisutraException;

	List<OrgObligationResponseDto> GetOrgObligationsByCriteria(Integer circularId, String obligationTitle,Integer obligationId)
			throws ComplisutraException;

	OrgCircularSummaryDto GetOrgCircularById(Integer id,Integer yearId,Integer orgId, Integer mainCircular) throws ComplisutraException;

	OrgEntityCircularDto UpdateOrgCircular(int id, OrgEntityCircularDto orgEntityCircularDto,Integer updateMainCircularOnly)
			throws ComplisutraException;



	List<DumpOrgDto> DumpCircular(int orgId, int yearId)
			throws ComplisutraException;
	
	boolean checkCircularStatus(Integer id)throws ComplisutraException;

	List<ParentOrgEntityDto> addEntitiesToParentOrg(ParentOrgEntityDto parentOrgEntityDto) throws ComplisutraException;

	List<ParentOrgEntityResponseDto> getEntitiesByParentOrg(Integer parentOrgId) throws ComplisutraException;

	List<OrgEntityResDto> getOrgEntitiesByOrgId(Integer orgId) throws ComplisutraException;

	List<OrgEntityDto> createOrgEntities(List<OrgEntityDto> orgEntityDtos) throws ComplisutraException;

	List<ParentOrgEntityDto> addOrUpdateEntitiesToParentOrg(ParentOrgEntityDto parentOrgEntityDto)
			throws ComplisutraException;

	List<OrgEntityDto> createOrUpdateOrgEntities(List<OrgEntityDto> orgEntityDtos) throws ComplisutraException;
	
	
}
