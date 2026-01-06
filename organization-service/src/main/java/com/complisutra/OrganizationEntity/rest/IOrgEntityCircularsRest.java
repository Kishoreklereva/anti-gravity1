package com.complisutra.OrganizationEntity.rest;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.complisutra.OrganizationEntity.app.services.model.OrgEntityCircularDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgObligationDto;
import com.complisutra.OrganizationEntity.app.services.model.ParentOrgEntityDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;

import jakarta.validation.Valid;


@RequestMapping(path = "${complisutra.api.url}/v1/orgentity", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IOrgEntityCircularsRest {
	
	@PostMapping("/CreateOrgCircular")
	public ResponseEntity<ComplisutraApiResponse> CreateOrgCircular(@Valid @RequestBody OrgEntityCircularDto orgEntityCircularDto) throws ComplisutraException;
	
	@GetMapping("/DumpCircular")
	public ResponseEntity<ComplisutraApiResponse> DumpCircular(@Valid @RequestParam("orgId") int orgId,@RequestParam("yearId") int yearId) throws ComplisutraException;

	 @GetMapping("/GetOrgCircularById")
	    ResponseEntity<ComplisutraApiResponse> GetOrgCircularById(@RequestParam(value="id", required=false) Integer id, @RequestParam(value="yearId", required=false) Integer yearId,@RequestParam(value = "orgId", required = false)Integer orgId, @RequestParam(value = "mainCircular", required = false)Integer mainCircular) throws ComplisutraException;
	 
	 @PutMapping("/UpdateOrgCircular")
	  ResponseEntity<ComplisutraApiResponse> UpdateOrgCircular(@RequestParam("id") int id, @RequestBody(required = false) OrgEntityCircularDto orgEntityCircularDto,
		        @RequestParam(required = false) Integer updateMainCircularOnly) throws ComplisutraException;
	 
	 
	@PostMapping("/CreateOrgObligation")
	public ResponseEntity<ComplisutraApiResponse> CreateOrgObligation(@Valid @RequestBody OrgObligationDto orgObligationDto) throws ComplisutraException;
	
	@GetMapping("/GetOrgObligations")
	    public ResponseEntity<ComplisutraApiResponse> GetOrgObligationsByCriteria(
	            @RequestParam(required = false) Integer circularId,
	            @RequestParam(required = false) String obligationTitle,
	            @RequestParam(required = false) Integer obligationId) throws ComplisutraException;
	 
	@PutMapping("/UpdateOrgObligation")
	    public ResponseEntity<ComplisutraApiResponse> UpdateOrgObligation(
	            @Valid @RequestBody OrgObligationDto orgObligationDto) throws ComplisutraException;
	 
	@GetMapping("/checkCompltedCircular")
	    ResponseEntity<ComplisutraApiResponse> checkCompltedCircular(@RequestParam(value="id", required=false) Integer id) throws ComplisutraException;

	@GetMapping("/getParentOrgEntityList")
	ResponseEntity<ComplisutraApiResponse> getEntitiesByParentOrg(@RequestParam(value="parentOrgId", required=true) Integer parentOrgId) throws ComplisutraException;

	@PostMapping("/createParentOrgEntity")
	ResponseEntity<ComplisutraApiResponse> addEntitiesToParentOrg(@Valid @RequestBody ParentOrgEntityDto parentOrgEntityDto)
			throws ComplisutraException;

	@GetMapping("/getOrgEntityList")
	ResponseEntity<ComplisutraApiResponse> getOrgEntitiesByOrgId(@RequestParam(value="orgId", required=true) Integer orgId) throws ComplisutraException;


	@PostMapping("/createOrgEntity")
	ResponseEntity<ComplisutraApiResponse> createOrgEntities(@Valid @RequestBody List<OrgEntityDto> orgEntityDtos)
			throws ComplisutraException;
	
	@PutMapping("/updateParentOrgEntity")
	ResponseEntity<ComplisutraApiResponse> addOrUpdateEntitiesToParentOrg(@Valid ParentOrgEntityDto parentOrgEntityDto)
			throws ComplisutraException;

	@PutMapping("/createOrUpdateOrgEntities")
	ResponseEntity<ComplisutraApiResponse> createOrUpdateOrgEntities(@Valid List<OrgEntityDto> orgEntityDtos)
			throws ComplisutraException;

}
