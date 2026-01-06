package com.complisutra.OrganizationEntity.app.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletionException;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.complisutra.OrganizationEntity.app.domain.entity.OrgEntity;
import com.complisutra.OrganizationEntity.app.domain.entity.OrgEntityCirculars;
import com.complisutra.OrganizationEntity.app.domain.entity.OrgObligation;
import com.complisutra.OrganizationEntity.app.domain.entity.ParentOrgEntity;
import com.complisutra.OrganizationEntity.app.domain.repository.OrgEntityCircularsRepository;
import com.complisutra.OrganizationEntity.app.domain.repository.OrgEntityRepository;
import com.complisutra.OrganizationEntity.app.domain.repository.OrgObligationRepository;
import com.complisutra.OrganizationEntity.app.domain.repository.ParentOrgEntityRepository;
import com.complisutra.OrganizationEntity.app.services.model.DumpOrgDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgCircularSummaryDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityCircularDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgEntityResDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgObligationDto;
import com.complisutra.OrganizationEntity.app.services.model.OrgObligationResponseDto;
import com.complisutra.OrganizationEntity.app.services.model.ParentOrgEntityDto;
import com.complisutra.OrganizationEntity.app.services.model.ParentOrgEntityResponseDto;
import com.complisutra.circularentity.app.domain.entity.CircularType;
import com.complisutra.circularentity.app.domain.repository.CircularTypeRepository;
import com.complisutra.circularentity.app.domain.repository.EntityCircularRepository;
import com.complisutra.circularentity.app.domain.repository.ObligationRepository;
import com.complisutra.circularentity.app.services.model.ObligationDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.organisation.app.domain.entity.Organisation;
import com.complisutra.organisation.app.domain.repository.OrganisationRepository;
import com.complisutra.parentorganisation.app.domain.repository.ParentOrganisationRepository;

import io.jsonwebtoken.lang.Collections;
import jakarta.persistence.EntityNotFoundException;

@Service

public class OrgEntityService extends AbstractApplicationService implements IOrgEntityService{
	
    private static final Logger LOGGER = LoggerFactory.getLogger(AbstractApplicationService.class);

	@Autowired
	private OrgEntityCircularsRepository orgEntityCircularsRepository;
	
	@Autowired
	private OrgObligationRepository orgObligationRepository;
	
	@Autowired
	private OrganisationRepository organisationRepository;
	
	@Autowired
	private ObligationRepository obligationRepository;
	
	@Autowired
	private EntityCircularRepository entityCircularRepository;
	
	@Autowired
	private ParentOrgEntityRepository parentOrgEntityRepository;
	
	@Autowired
	private OrgEntityRepository orgEntityRepository;
	
	@Autowired
	private CircularTypeRepository circularTypeRepository;
	
	@Autowired
	private ParentOrganisationRepository parentOrganisationRepository;


	@Override
	public OrgEntityCircularDto CreateOrgCircular(OrgEntityCircularDto orgEntityCircularDto) throws ComplisutraException {
	    Optional<OrgEntityCirculars> circularTypeExists = orgEntityCircularsRepository.findByCircularName(orgEntityCircularDto.getCircularTitle());
	    if (!circularTypeExists.isPresent()) {
	        throw new CompletionException(new Exception("Circular Title already Exist."));
	    }
	    
	    Optional<Organisation> existingOrgOptional = organisationRepository.findById(orgEntityCircularDto.getOrgId());
	    if (!existingOrgOptional.isPresent()) {
	        throw new ComplisutraException("Organisation ID not found.");
	    }

	    OrgEntityCirculars create = new OrgEntityCirculars();
	    ClazzAssembler.dtoToEntityMapping(orgEntityCircularDto, create);
	    create = orgEntityCircularsRepository.save(create);
	    ClazzAssembler.persistenceObjToDto(create, orgEntityCircularDto);

	    return orgEntityCircularDto;
	}

	@Override
	public List<DumpOrgDto> DumpCircular(int orgId, int yearId) throws ComplisutraException {
	     System.out.println("Column " + orgId +"rrrr" + yearId);

//		Optional<OrgEntityCirculars> circularExist = orgEntityCircularsRepository.fetchByyearIdAndorgId(orgId,yearId);
     Optional<OrgEntityCirculars> circularExist = orgEntityCircularsRepository.fetchByyearIdAndorgId(orgId,yearId);
//     System.out.println("Column " + circularExist.isPresent()+circularExist.get().getFileName());

		if (circularExist.isPresent()) {
		    OrgEntityCirculars circularExisting = circularExist.get();
//		    List<Object[]> circularData = entityCircularRepository.findNextCircularByYearIdAndFileName(yearId,circularExisting.getFileName());
		    List<Object[]> circularData = entityCircularRepository.findCircularByYear(yearId);

		    circularData.forEach(row -> {
		        for (int i = 0; i < row.length; i++) {
		            System.out.println("Column " + i + ": Value = " + row[i] + ", Type = " + (row[i] != null ? row[i].getClass().getName() : "null"));
		        }
		    });
		    Map<Integer, DumpOrgDto> circularMap = new HashMap<>();

		    circularData.forEach(row -> {
		        try {
		            // Get circular ID
		            Integer circularId = ComplisutraUtil.optInt.apply(row[0]);

		            // Check if the circular already exists in the map
		            DumpOrgDto circularDto = circularMap.getOrDefault(circularId, new DumpOrgDto());

		            // Populate circular details if not already present
		            if (!circularMap.containsKey(circularId)) {
		                circularDto.setCircularId(circularId);
		                circularDto.setYearId(ComplisutraUtil.optInt.apply(row[1]));
		                circularDto.setCircularName(ComplisutraUtil.optString.apply(row[2]));
		                circularDto.setStatus(row[3] != null ? (Boolean) row[3] : null);
		                circularDto.setCircularDate(ComplisutraUtil.optLocalDate.apply(row[4]));
		                circularDto.setDescription(ComplisutraUtil.optString.apply(row[5]));
		                circularDto.setMandateDate(ComplisutraUtil.optLocalDate.apply(row[6]));
		                circularDto.setUrl(ComplisutraUtil.optString.apply(row[7]));
		                circularDto.setCircularNumber(ComplisutraUtil.optString.apply(row[8]));
//		                circularDto.setCrossLinkage(ComplisutraUtil.optString.apply(row[9]));
		                circularDto.setFileName(ComplisutraUtil.optString.apply(row[9]));
		                circularDto.setStoredFilename(ComplisutraUtil.optString.apply(row[10]));
		                circularDto.setYear(ComplisutraUtil.optInt.apply(row[21]));
		                circularDto.setEntityName(ComplisutraUtil.optString.apply(row[22]));
		                circularDto.setOptionName(ComplisutraUtil.optString.apply(row[23]));
		                circularDto.setObligation(new ArrayList<>()); // Initialize obligations list
		            }

		            // Add obligation if present
		            if (row[14] != null) {
		                ObligationDto obligationDto = new ObligationDto();
		                obligationDto.setObligationId(ComplisutraUtil.optInt.apply(row[13]));
		                obligationDto.setCircularId(circularId);
		                obligationDto.setRiskDescription(ComplisutraUtil.optString.apply(row[14]));
		                obligationDto.setObligation(ComplisutraUtil.optString.apply(row[15]));
		                obligationDto.setRegulatoryRisk(ComplisutraUtil.optString.apply(row[16]));
//		                obligationDto.setDateOfCircular(row[16] != null ? row[18].toString() : null);
		                obligationDto.setCrossLinkageReference(ComplisutraUtil.optString.apply(row[17]));
		                obligationDto.setCrossLinkageCircularNumber(ComplisutraUtil.optString.apply(row[18]));
		                obligationDto.setSuggestiveControls(ComplisutraUtil.optString.apply(row[19]));
		                obligationDto.setCircularsComplianceDate(ComplisutraUtil.optLocalDate.apply(row[20]));

		                // Add to the obligations list
		                List<ObligationDto> obligations = circularDto.getObligation();
		                obligations.add(obligationDto);
		            }

		            // Put the updated circularDto back into the map
		            circularMap.put(circularId, circularDto);

		        } catch (ClassCastException e) {
		            LOGGER.error("Type mismatch for row: {}", Arrays.toString(row), e);
		        } catch (Exception e) {
		            LOGGER.error("Unexpected error processing row: {}", Arrays.toString(row), e);
		        }
		    });

		    circularMap.values().forEach(dto -> {
		        // Step 1: Fetch all OrgEntityCirculars with the same circularNumber
		    	System.out.println("dto.getCircularNumber().trim()"+ dto.getCircularNumber().trim());
		        List<OrgEntityCirculars> existingCirculars = orgEntityCircularsRepository.findByCircularNumberAndOrgId(dto.getCircularNumber().trim(),orgId);
//		    	System.out.println("dto.getCircularNumber().trim()"+ existingCirculars.get(0));

		        OrgEntityCirculars orgEntityCircular;

		        if (!existingCirculars.isEmpty()) {
		        	
		            // Step 2: Update the first matching record
		            orgEntityCircular = existingCirculars.get(0); // Pick the first record to update
		            boolean isComplete = orgEntityCircular.isComplete();
		            Integer mainCircular = orgEntityCircular.getMainCircular();

		            orgEntityCircular.setYearId(dto.getYearId());
		            orgEntityCircular.setYear(dto.getYear());
		            orgEntityCircular.setOrgId(orgId);
		            orgEntityCircular.setCircularTitle(dto.getCircularName());
		            orgEntityCircular.setComplete(isComplete);
		            orgEntityCircular.setCircularDate(dto.getCircularDate() != null ? dto.getCircularDate() : null);
		            orgEntityCircular.setCircularSummary(dto.getDescription());
		            orgEntityCircular.setCircularMandateDate(dto.getMandateDate() != null ? dto.getMandateDate() : null);
		            orgEntityCircular.setUrl(dto.getUrl());
		            orgEntityCircular.setFileName(dto.getFileName());
		            orgEntityCircular.setStoredfileName(dto.getStoredFilename());
		            orgEntityCircular.setEntityName(dto.getEntityName());
		            orgEntityCircular.setEntityOptionName(dto.getOptionName());
		            orgEntityCircular.setMainCircular(mainCircular);
		        } else {
		            // Step 3: Create a new circular if no matches are found
		            orgEntityCircular = new OrgEntityCirculars();
		            orgEntityCircular.setYearId(dto.getYearId());
		            orgEntityCircular.setYear(dto.getYear());
		            orgEntityCircular.setOrgId(orgId);
		            orgEntityCircular.setCircularTitle(dto.getCircularName());
		            orgEntityCircular.setComplete(false);
		            orgEntityCircular.setCircularDate(dto.getCircularDate() != null ? dto.getCircularDate() : null);
		            orgEntityCircular.setCircularSummary(dto.getDescription());
		            orgEntityCircular.setCircularMandateDate(dto.getMandateDate() != null ? dto.getMandateDate() : null);
		            orgEntityCircular.setUrl(dto.getUrl());
		            orgEntityCircular.setCircularNumber(dto.getCircularNumber());
		            orgEntityCircular.setFileName(dto.getFileName());
		            orgEntityCircular.setStoredfileName(dto.getStoredFilename());
		            orgEntityCircular.setEntityName(dto.getEntityName());
		            orgEntityCircular.setEntityOptionName(dto.getOptionName());
		        }

		        // Save or update the OrgEntityCircular
		        OrgEntityCirculars savedCircular = orgEntityCircularsRepository.save(orgEntityCircular);

		        // Step 4: Handle OrgObligations
		        dto.getObligation().forEach(obligationDto -> {
		            // Check if the obligation already exists by `getObligation`
		        	System.out.println("savedCircular.getId(), obligationDto.getObligation().trim()"+savedCircular.getId()+ obligationDto.getObligation().trim());
//		            OrgObligation existingObligation = orgObligationRepository.findByEntityCircularAndObligation(
//		                savedCircular.getId(), obligationDto.getObligation().trim()
//		            );
		            
		        	
		            List<OrgObligation> obligations = orgObligationRepository.findByEntityCircularAndObligation(savedCircular.getId(),obligationDto.getObligation().trim());
		            if (!obligations.isEmpty()) {
		                OrgObligation firstObligation = obligations.get(0); // Use the first result or define custom logic
		                // Process `firstObligation`
		            }
		            
		            OrgObligation existingObligation = obligations.get(0);

		            if (existingObligation != null) {
		                // Update the existing obligation
		                existingObligation.setRiskDescription(obligationDto.getRiskDescription());
		                existingObligation.setRegulatoryRisk(obligationDto.getRegulatoryRisk());
		                existingObligation.setCrossLinkageReference(obligationDto.getCrossLinkageReference());
		                existingObligation.setCrossLinkageCircularNumber(obligationDto.getCrossLinkageCircularNumber());
		                existingObligation.setSuggestiveControls(obligationDto.getSuggestiveControls());
		                existingObligation.setCircularsComplianceDate(ComplisutraUtil.optString.apply(obligationDto.getCircularsComplianceDate()));
		                orgObligationRepository.save(existingObligation);
		            } else {
		                // Create a new obligation
		                OrgObligation newObligation = new OrgObligation();
		                newObligation.setEntityCircular(savedCircular); // Associate with the saved circular
		                newObligation.setRiskDescription(obligationDto.getRiskDescription());
		                newObligation.setObligation(obligationDto.getObligation());
		                newObligation.setRegulatoryRisk(obligationDto.getRegulatoryRisk());
		                newObligation.setCrossLinkageReference(obligationDto.getCrossLinkageReference());
		                newObligation.setCrossLinkageCircularNumber(obligationDto.getCrossLinkageCircularNumber());
		                newObligation.setSuggestiveControls(obligationDto.getSuggestiveControls());
		                newObligation.setCircularsComplianceDate(ComplisutraUtil.optString.apply(obligationDto.getCircularsComplianceDate()));
		                orgObligationRepository.save(newObligation);
		            }
		        });
		    });

		    
		    
		    
		    
//		    circularMap.values().forEach(dto -> {
//		        // Step 1: Save the OrgEntityCircular
//		        final OrgEntityCirculars orgEntityCircular = new OrgEntityCirculars();  // Make this effectively final
//		        orgEntityCircular.setYearId(dto.getYearId());
//		        orgEntityCircular.setYear(dto.getYear());
//		        orgEntityCircular.setOrgId(orgId);
//		        orgEntityCircular.setCircularTitle(dto.getCircularName());
//		        orgEntityCircular.setComplete(false);
//		        orgEntityCircular.setCircularDate(dto.getCircularDate() != null ? dto.getCircularDate() : null);
//		        orgEntityCircular.setCircularSummary(dto.getDescription());
//		        orgEntityCircular.setCircularMandateDate(dto.getMandateDate() != null ?  dto.getMandateDate() : null);
//		        orgEntityCircular.setUrl(dto.getUrl());
//		        orgEntityCircular.setCircularNumber(dto.getCircularNumber());
//		        orgEntityCircular.setFileName(dto.getFileName());
//		        orgEntityCircular.setStoredfileName(dto.getStoredFilename());
//		        orgEntityCircular.setEntityName(dto.getEntityName());
//		        orgEntityCircular.setEntityOptionName(dto.getOptionName());
//
//		        OrgEntityCirculars circular = orgEntityCircularsRepository.save(orgEntityCircular);
//
//		        // Step 2: Save OrgObligations
//		        List<OrgObligation> obligations = new ArrayList<>();
//		        dto.getObligation().forEach(obligationDto -> {
//		            // Use orgEntityCircular directly; it is final and effectively final here
//		            OrgObligation orgObligation = new OrgObligation();
//		            orgObligation.setEntityCircular(circular); // Set the entityCircular directly
//		            orgObligation.setRiskDescription(obligationDto.getRiskDescription());
//		            orgObligation.setObligation(obligationDto.getObligation());
//		            orgObligation.setRegulatoryRisk(obligationDto.getRegulatoryRisk());
////		            orgObligation.setDateOfCircular(obligationDto.getDateOfCircular());
//		            orgObligation.setCrossLinkageReference(obligationDto.getCrossLinkageReference());
//		            orgObligation.setCrossLinkageCircularNumber(obligationDto.getCrossLinkageCircularNumber());
//		            orgObligation.setSuggestiveControls(obligationDto.getSuggestiveControls());
//		            orgObligation.setCircularsComplianceDate(ComplisutraUtil.optString.apply(obligationDto.getCircularsComplianceDate()));
//
//		            obligations.add(orgObligation);
//		        });
//
//		        // Save all obligations at once
//		        orgObligationRepository.saveAll(obligations);
//		    });

//		    LOGGER.warn("No circular found for orgId: {} and yearId: {}", orgId, yearId);
		    return new ArrayList<>(circularMap.values());
		} else {
		
			System.out.println("updatedddddddddddddddddddddddd");
		
	    List<Object[]> circularData = entityCircularRepository.findCircularByYear(yearId);

//	    if (circularData.isEmpty()) {
//	        throw new ComplisutraException("No EntityCircular data found for the specified year.");
//	    }

	    // Log data for debugging
	    circularData.forEach(row -> {
	        for (int i = 0; i < row.length; i++) {
	            System.out.println("Column " + i + ": Value = " + row[i] + ", Type = " + (row[i] != null ? row[i].getClass().getName() : "null"));
	        }
	    });

	    // Map circular data to DTO
	    Map<Integer, DumpOrgDto> circularMap = new HashMap<>();

	    circularData.forEach(row -> {
	        try {
	            // Get circular ID
	            Integer circularId = ComplisutraUtil.optInt.apply(row[0]);

	            // Check if the circular already exists in the map
	            DumpOrgDto circularDto = circularMap.getOrDefault(circularId, new DumpOrgDto());

	            // Populate circular details if not already present
	            if (!circularMap.containsKey(circularId)) {
	                circularDto.setCircularId(circularId);
	                circularDto.setYearId(ComplisutraUtil.optInt.apply(row[1]));
	                circularDto.setCircularName(ComplisutraUtil.optString.apply(row[2]));
	                circularDto.setStatus(row[3] != null ? (Boolean) row[3] : null);
	                circularDto.setCircularDate(ComplisutraUtil.optLocalDate.apply(row[4]));
	                circularDto.setDescription(ComplisutraUtil.optString.apply(row[5]));
	                circularDto.setMandateDate(ComplisutraUtil.optLocalDate.apply(row[6]));
	                circularDto.setUrl(ComplisutraUtil.optString.apply(row[7]));
	                circularDto.setCircularNumber(ComplisutraUtil.optString.apply(row[8]));
//	                circularDto.setCrossLinkage(ComplisutraUtil.optString.apply(row[9]));
	                circularDto.setFileName(ComplisutraUtil.optString.apply(row[9]));
	                circularDto.setStoredFilename(ComplisutraUtil.optString.apply(row[10]));
	                circularDto.setYear(ComplisutraUtil.optInt.apply(row[21]));
	                circularDto.setEntityName(ComplisutraUtil.optString.apply(row[22]));
	                circularDto.setOptionName(ComplisutraUtil.optString.apply(row[23]));
	                circularDto.setObligation(new ArrayList<>()); // Initialize obligations list
	            }

	            // Add obligation if present
	            if (row[14] != null) {
	                ObligationDto obligationDto = new ObligationDto();
	                obligationDto.setObligationId(ComplisutraUtil.optInt.apply(row[13]));
	                obligationDto.setCircularId(circularId);
	                obligationDto.setRiskDescription(ComplisutraUtil.optString.apply(row[14]));
	                obligationDto.setObligation(ComplisutraUtil.optString.apply(row[15]));
	                obligationDto.setRegulatoryRisk(ComplisutraUtil.optString.apply(row[16]));
//	                obligationDto.setDateOfCircular(row[16] != null ? row[18].toString() : null);
	                obligationDto.setCrossLinkageReference(ComplisutraUtil.optString.apply(row[17]));
	                obligationDto.setCrossLinkageCircularNumber(ComplisutraUtil.optString.apply(row[18]));
	                obligationDto.setSuggestiveControls(ComplisutraUtil.optString.apply(row[19]));
	                obligationDto.setCircularsComplianceDate(ComplisutraUtil.optLocalDate.apply(row[20]));

	                // Add to the obligations list
	                List<ObligationDto> obligations = circularDto.getObligation();
	                obligations.add(obligationDto);
	            }

	            // Put the updated circularDto back into the map
	            circularMap.put(circularId, circularDto);

	        } catch (ClassCastException e) {
//	            LOGGER.error("Type mismatch for row: {}", Arrays.toString(row), e);
	        } catch (Exception e) {
//	            LOGGER.error("Unexpected error processing row: {}", Arrays.toString(row), e);
	        }
	    });

	    circularMap.values().forEach(dto -> {
	        // Step 1: Save the OrgEntityCircular
	        final OrgEntityCirculars orgEntityCircular = new OrgEntityCirculars();  // Make this effectively final
	        orgEntityCircular.setYearId(dto.getYearId());
	        orgEntityCircular.setYear(dto.getYear());
	        orgEntityCircular.setOrgId(orgId);
	        orgEntityCircular.setCircularTitle(dto.getCircularName());
	        orgEntityCircular.setComplete(false);
	        orgEntityCircular.setCircularDate(dto.getCircularDate() != null ? dto.getCircularDate() : null);
	        orgEntityCircular.setCircularSummary(dto.getDescription());
	        orgEntityCircular.setCircularMandateDate(dto.getMandateDate() != null ?  dto.getMandateDate() : null);
	        orgEntityCircular.setUrl(dto.getUrl());
	        orgEntityCircular.setCircularNumber(dto.getCircularNumber());
	        orgEntityCircular.setFileName(dto.getFileName());
	        orgEntityCircular.setStoredfileName(dto.getStoredFilename());
	        orgEntityCircular.setEntityName(dto.getEntityName());
	        orgEntityCircular.setEntityOptionName(dto.getOptionName());

	        OrgEntityCirculars circular = orgEntityCircularsRepository.save(orgEntityCircular);

	        // Step 2: Save OrgObligations
	        List<OrgObligation> obligations = new ArrayList<>();
	        dto.getObligation().forEach(obligationDto -> {
	            // Use orgEntityCircular directly; it is final and effectively final here
	            OrgObligation orgObligation = new OrgObligation();
	            orgObligation.setEntityCircular(circular); // Set the entityCircular directly
	            orgObligation.setRiskDescription(obligationDto.getRiskDescription());
	            orgObligation.setObligation(obligationDto.getObligation());
	            orgObligation.setRegulatoryRisk(obligationDto.getRegulatoryRisk());
//	            orgObligation.setDateOfCircular(obligationDto.getDateOfCircular());
	            orgObligation.setCrossLinkageReference(obligationDto.getCrossLinkageReference());
	            orgObligation.setCrossLinkageCircularNumber(obligationDto.getCrossLinkageCircularNumber());
	            orgObligation.setSuggestiveControls(obligationDto.getSuggestiveControls());
	            orgObligation.setCircularsComplianceDate(ComplisutraUtil.optString.apply(obligationDto.getCircularsComplianceDate()));

	            obligations.add(orgObligation);
	        });

	        // Save all obligations at once
	        orgObligationRepository.saveAll(obligations);
	    });

//	    LOGGER.warn("No circular found for orgId: {} and yearId: {}", orgId, yearId);
	    return new ArrayList<>(circularMap.values());
			}
	    // Return the list of DumpOrgDto from the map
	  
	}


//
//	@Override
//	public List<DumpOrgDto> DumpCircular(int orgId, int year) throws ComplisutraException {
//	    List<Object[]> circularData = entityCircularRepository.findCircularByYear(year);
//
//	    if (circularData.isEmpty()) {
//	        throw new ComplisutraException("No EntityCircular data found for the specified year.");
//	    }
//
//	    // Log data for debugging
//	    circularData.forEach(row -> {
//	        for (int i = 0; i < row.length; i++) {
//	            System.out.println("Column " + i + ": Value = " + row[i] + ", Type = " + (row[i] != null ? row[i].getClass().getName() : "null"));
//	        }
//	    });
//
//	    // Map circular data to DTO
//	    Map<Integer, DumpOrgDto> circularMap = new HashMap<>();
//
//	    circularData.forEach(row -> {
//	        try {
//	            // Get circular ID
//	            Integer circularId = ComplisutraUtil.optInt.apply(row[0]);
//
//	            // Check if the circular already exists in the map
//	            DumpOrgDto circularDto = circularMap.getOrDefault(circularId, new DumpOrgDto());
//	            
//	            // Populate circular details if not already present
//	            if (!circularMap.containsKey(circularId)) {
//	                circularDto.setCircularId(circularId);
//	                circularDto.setYearId(ComplisutraUtil.optInt.apply(row[1]));
//	                circularDto.setCircularName(ComplisutraUtil.optString.apply(row[2]));
//	                circularDto.setStatus(row[3] != null ? (Boolean) row[3] : null);
//	                circularDto.setCircularDate(row[4] != null ? row[4].toString() : null);
//	                circularDto.setDescription(ComplisutraUtil.optString.apply(row[5]));
//	                circularDto.setMandateDate(row[6] != null ? row[6].toString() : null);
//	                circularDto.setUrl(ComplisutraUtil.optString.apply(row[7]));
//	                circularDto.setCircularNumber(ComplisutraUtil.optString.apply(row[8]));
//	                circularDto.setCrossLinkage(ComplisutraUtil.optString.apply(row[9]));
//	                circularDto.setFileName(ComplisutraUtil.optString.apply(row[10]));
//	                circularDto.setStoredFilename(ComplisutraUtil.optString.apply(row[11]));
//	                circularDto.setCreatedAt(ComplisutraUtil.optString.apply(row[12]));
//	                circularDto.setUpdatedAt(ComplisutraUtil.optString.apply(row[13]));
//	                circularDto.setYear(ComplisutraUtil.optInt.apply(row[23]));
//	                circularDto.setEntityName(ComplisutraUtil.optString.apply(row[24]));
//	                circularDto.setOptionName(ComplisutraUtil.optString.apply(row[25]));
//	                circularDto.setObligation(new ArrayList<>()); // Initialize obligations list
//	            }
//
//	            // Add obligation if present
//	            if (row[14] != null) {
//	                ObligationDto obligationDto = new ObligationDto();
//	                obligationDto.setObligationId(ComplisutraUtil.optInt.apply(row[14]));
//	                obligationDto.setCircularId(circularId);
//	                obligationDto.setRiskDescription(ComplisutraUtil.optString.apply(row[13]));
//	                obligationDto.setObligation(ComplisutraUtil.optString.apply(row[14]));
//	                obligationDto.setRegulatoryRisk(ComplisutraUtil.optString.apply(row[15]));
//	                obligationDto.setDateOfCircular(row[16] != null ? row[16].toString() : null);
//	                obligationDto.setCrossLinkageReference(ComplisutraUtil.optString.apply(row[17]));
//	                obligationDto.setCrossLinkageCircularNumber(ComplisutraUtil.optString.apply(row[18]));
//	                obligationDto.setSuggestiveControls(ComplisutraUtil.optString.apply(row[19]));
//	                obligationDto.setCircularsComplianceDate(row[20] != null ? row[20].toString() : null);
//
//	                // Add to the obligations list
//	                List<ObligationDto> obligations = circularDto.getObligation();
//	                obligations.add(obligationDto);
//	            }
//
//	            // Put the updated circularDto back into the map
//	            circularMap.put(circularId, circularDto);
//
//	        } catch (ClassCastException e) {
//	            LOGGER.error("Type mismatch for row: {}", Arrays.toString(row), e);
//	        } catch (Exception e) {
//	            LOGGER.error("Unexpected error processing row: {}", Arrays.toString(row), e);
//	        }
//	    });
//
//	    // Return the list of DumpOrgDto from the map
//	    return new ArrayList<>(circularMap.values());
//	}


	
//	public OrgEntityCircularDto DumpCircular(int orgId, int year) throws ComplisutraException {
//	    LOGGER.info("Processing OrgEntityCirculars for orgId: {} and year: {}", orgId, year);
//
//	    Optional<OrgEntityCirculars> orgEntityCircularsOpt = orgEntityCircularsRepository.findByOrgIdAndYear(orgId, year);
//	    if (orgEntityCircularsOpt.isPresent()) {
//	        LOGGER.info("Found OrgEntityCirculars in the repository for orgId: {} and year: {}", orgId, year);
//	        return ClazzAssembler.entityToDtoMapping(orgEntityCircularsOpt.get(), new OrgEntityCircularDto());
//	    }
//
//	    LOGGER.info("Fetching circular data for year: {}", year);
//	    List<> circularData = entityCircularRepository.findCircularByYear(year);
//
//	    if (circularData.isEmpty()) {
//	        throw new ComplisutraException("No circular data found for the specified year.");
//	    }
//
//	    List<OrgEntityCirculars> orgEntityCircularsList = circularData.stream()
//	            .map(data -> {
//	                OrgEntityCirculars orgEntityCircular = new OrgEntityCirculars();
//	                orgEntityCircular.setOrgId(orgId);
//	                orgEntityCircular.setCircularTitle((String) data[1]); // Assuming column order matches query
//	                orgEntityCircular.setCircularDate((Date) data[2]);
//	                orgEntityCircular.setCircularSummary((String) data[3]);
//	                orgEntityCircular.setCircularMandateDate((Date) data[4]);
//	                orgEntityCircular.setFileName((String) data[5]);
//	                orgEntityCircular.setStoredfileName((String) data[6]);
//	                orgEntityCircular.setComplete(false);
//	                orgEntityCircular.setUrl((String) data[7]);
//	                orgEntityCircular.setCircularNumber((String) data[8]);
//	                orgEntityCircular.setYear(year);
//	                return orgEntityCircular;
//	            })
//	            .collect(Collectors.toList());
//
//	    LOGGER.info("Saving OrgEntityCirculars for orgId: {} and year: {}", orgId, year);
//	    List<OrgEntityCirculars> savedCirculars = orgEntityCircularsRepository.saveAll(orgEntityCircularsList);
//
//	    List<OrgObligation> allObligations = new ArrayList<>();
//
//	    for (Object[] data : circularData) {
//	        Integer circularId = (Integer) data[0]; // Assuming the first column is `circular_id`
//	        Optional<OrgEntityCirculars> savedCircularOpt = savedCirculars.stream()
//	                .filter(orgCircular -> orgCircular.getCircularTitle().equals(data[1])) // Assuming `data[1]` is `circular_name`
//	                .findFirst();
//
//	        if (savedCircularOpt.isPresent()) {
//	            OrgEntityCirculars savedCircular = savedCircularOpt.get();
//
//	            // Fetch obligations from repository or another source
//	            List<Object[]> obligationsData = obligationRepository.findObligationsByCircularId(circularId);
//	            obligationsData.forEach(obligation -> {
//	                OrgObligation orgObligation = new OrgObligation();
//	                orgObligation.setEntityCircular(savedCircular);
//	                orgObligation.setRiskDescription((String) obligation[1]);
//	                orgObligation.setObligation((String) obligation[2]);
//	                orgObligation.setRegulatoryRisk((String) obligation[3]);
//	                orgObligation.setDateOfCircular((Date) obligation[4]);
//	                orgObligation.setCrossLinkageReference((String) obligation[5]);
//	                orgObligation.setCrossLinkageCircularNumber((String) obligation[6]);
//	                orgObligation.setSuggestiveControls((String) obligation[7]);
//	                orgObligation.setCircularsComplianceDate((Date) obligation[8]);
//
//	                allObligations.add(orgObligation);
//	            });
//	            LOGGER.info("Mapped obligations for circular ID: {}", circularId);
//	        } else {
//	            LOGGER.warn("No saved circular found for circular ID: {}", circularId);
//	        }
//	    }
//
//	    if (!allObligations.isEmpty()) {
//	        orgObligationRepository.saveAll(allObligations);
//	        LOGGER.info("Saved all mapped obligations.");
//	    } else {
//	        LOGGER.warn("No obligations to save.");
//	    }
//
//	    if (!savedCirculars.isEmpty()) {
//	        LOGGER.info("Returning first saved OrgEntityCircular as DTO.");
//	        return ClazzAssembler.entityToDtoMapping(savedCirculars.get(0), new OrgEntityCircularDto());
//	    } else {
//	        throw new ComplisutraException("Failed to save OrgEntityCirculars.");
//	    }
//	}

	
//	public OrgEntityCircularDto DumpCircular(int orgId, int year) throws ComplisutraException {
//		LOGGER.info("Found OrgEntityCirculars: {}",orgId);
//	    Optional<OrgEntityCirculars> orgEntityCircularsOpt = orgEntityCircularsRepository.findByOrgIdAndYear(orgId, year);
//	    LOGGER.info("Found OrgEntityCirculars: {}",year,orgId);
//	    if (orgEntityCircularsOpt.isPresent()) {
//	        OrgEntityCirculars orgEntityCirculars = orgEntityCircularsOpt.get();
//	        LOGGER.info("Found OrgEntityCirculars: {}", orgEntityCirculars);
//	        // Map the existing entity to DTO and return
//	        return ClazzAssembler.entityToDtoMapping(orgEntityCirculars, new OrgEntityCircularDto());
//	    } else {
//			LOGGER.info("Found OrgEntityCirculareeeeees: {}",orgId);
//
//	        List<Object[]> circularData = entityCircularRepository.findCircularByYear(year);
//
//
//	        if (circularData.isEmpty()) {
//	            throw new ComplisutraException("No EntityCircular data found for the specified year.");
//	        }
//
//	        // Transform and prepare OrgEntityCirculars entities to be saved
//	        List<OrgEntityCirculars> orgEntityCircularsList = circularData.stream()
//	                .map(entityCircular -> {
//	                    OrgEntityCirculars orgEntityCircular = new OrgEntityCirculars();
//	                    orgEntityCircular.setOrgId(orgId);
//	                    orgEntityCircular.setCircularTitle(entityCircular);
//	                    orgEntityCircular.setCircularDate(entityCircular.getCircularDate());
//	                    orgEntityCircular.setCircularSummary(entityCircular.getDescription());
//	                    orgEntityCircular.setCircularMandateDate(entityCircular.getMandateDate());
//	                    orgEntityCircular.setFileName(entityCircular.getFileName());
//	                    orgEntityCircular.setStoredfileName(entityCircular.getStoredfilename());
//	                    orgEntityCircular.setComplete(false);
//	                    orgEntityCircular.setUrl(entityCircular.getUrl());
//	                    orgEntityCircular.setCircularNumber(entityCircular.getCircularNumber());
//	                    orgEntityCircular.setYear(year);
//	                    return orgEntityCircular;
//	                })
//	                .collect(Collectors.toList());
//
//	        // Save all OrgEntityCirculars to the repository
//	        List<OrgEntityCirculars> savedCirculars = orgEntityCircularsRepository.saveAll(orgEntityCircularsList);
//	        LOGGER.info("Successfully saved OrgEntityCirculars: {}", savedCirculars);
//
//	        // Prepare a list to collect all OrgObligations
//	        List<OrgObligation> allObligations = new ArrayList<>();
//
//	        // Iterate through each EntityCircular to map and collect obligations
//	        for (EntityCircular entityCircular : circularData) {
//	            // Find the corresponding saved OrgEntityCircular
//	            Optional<OrgEntityCirculars> savedCircularOpt = savedCirculars.stream()
//	                    .filter(orgCircular -> orgCircular.getCircularTitle().equals(entityCircular.getCircularName()))
//	                    .findFirst();
//
//	            if (savedCircularOpt.isPresent()) {
//	                OrgEntityCirculars savedCircular = savedCircularOpt.get();
//
//	                // Check if the EntityCircular has obligations
//	                if (entityCircular.getObligations() != null && !entityCircular.getObligations().isEmpty()) {
//	                    // Map each obligation to OrgObligation and associate with the saved circular
//	                    List<OrgObligation> obligations = entityCircular.getObligations().stream()
//	                            .map(obligation -> {
//	                                OrgObligation orgObligation = new OrgObligation();
//	                                orgObligation.setEntityCircular(savedCircular);
//	                                orgObligation.setRiskDescription(obligation.getRiskDescription());
//	                                orgObligation.setObligation(obligation.getObligation());
//	                                orgObligation.setRegulatoryRisk(obligation.getRegulatoryRisk());
//	                                orgObligation.setDateOfCircular(obligation.getDateOfCircular());
//	                                orgObligation.setCrossLinkageReference(obligation.getCrossLinkageReference());
//	                                orgObligation.setCrossLinkageCircularNumber(obligation.getCrossLinkageCircularNumber());
//	                                orgObligation.setSuggestiveControls(obligation.getSuggestiveControls());
//	                                orgObligation.setCircularsComplianceDate(obligation.getCircularsComplianceDate());
//	                                orgObligation.setDateOfCircular(obligation.getDateOfCircular());
//	                                
//	                                return orgObligation;
//	                            })
//	                            .collect(Collectors.toList());
//
//	                    // Add mapped obligations to the main list
//	                    allObligations.addAll(obligations);
//	                    LOGGER.info("Mapped obligations for circular: {}", entityCircular.getCircularName());
//	                } else {
//	                    LOGGER.info("No obligations found for circular: {}", entityCircular.getCircularName());
//	                }
//	            } else {
//	                LOGGER.warn("No saved circular found matching circular name: {}", entityCircular.getCircularName());
//	            }
//	        }
//
//	        // Save all mapped obligations in a single batch
//	        if (!allObligations.isEmpty()) {
//	            orgObligationRepository.saveAll(allObligations);
//	            LOGGER.info("Saved all obligations for the circulars.");
//	        } else {
//	            LOGGER.warn("No obligations to save.");
//	        }
//
//	        // Optionally, you can choose to return a list of DTOs instead of a single DTO
//	        // For this example, we'll return the first saved circular as DTO
//	        if (!savedCirculars.isEmpty()) {
//	            return ClazzAssembler.entityToDtoMapping(savedCirculars.get(0), new OrgEntityCircularDto());
//	        } else {
//	            throw new ComplisutraException("Failed to save OrgEntityCirculars.");
//	        }
//	    }
//	}
//	
	
	@Override
	public OrgEntityCircularDto UpdateOrgCircular(int id, OrgEntityCircularDto orgEntityCircularDto, Integer updateMainCircularOnly) throws ComplisutraException {
	    // Check if the circular exists
	    Optional<OrgEntityCirculars> existingCircularOptional = orgEntityCircularsRepository.findById(id);
	    if (!existingCircularOptional.isPresent()) {
	        throw new ComplisutraException("Circular ID not found.");
	    }

	    OrgEntityCirculars existingCircular = existingCircularOptional.get();

	    // Update only mainCircular if specified
	    
	    if (updateMainCircularOnly != null) {
	        existingCircular.setMainCircular(updateMainCircularOnly);
	    }else if (orgEntityCircularDto != null  && orgEntityCircularDto.isComplete()) {
	        // Update only the complete field
	        existingCircular.setComplete(orgEntityCircularDto.isComplete());
	    }  else {
	        // Handle null orgEntityCircularDto
	        if (orgEntityCircularDto == null) {
	            throw new ComplisutraException("Request body is missing. Cannot update other fields.");
	        }

	        // Validate Organisation ID if orgEntityCircularDto is provided
	        Optional<Organisation> existingOrgOptional = organisationRepository.findById(orgEntityCircularDto.getOrgId());
	        if (!existingOrgOptional.isPresent()) {
	            throw new ComplisutraException("Organisation ID not found.");
	        }

	        // Map all fields from DTO to the entity
	        ClazzAssembler.dtoToEntityMapping(orgEntityCircularDto, existingCircular);
	    }

	    // Save the updated entity
	    OrgEntityCirculars updatedCircular = orgEntityCircularsRepository.save(existingCircular);

	    // Convert the updated entity to DTO
	    OrgEntityCircularDto result = new OrgEntityCircularDto();
	    ClazzAssembler.persistenceObjToDto(updatedCircular, result);

	    return result;
	}

//	@Override
//	public OrgEntityCircularDto UpdateOrgCircular(int id, OrgEntityCircularDto orgEntityCircularDto,Integer updateMainCircularOnly) throws ComplisutraException {
//	    // Check if the circular exists
//	    Optional<OrgEntityCirculars> existingCircularOptional = orgEntityCircularsRepository.findById(id);
//	    if (!existingCircularOptional.isPresent()) {
//	        throw new ComplisutraException("Circular ID not found.");
//	    }
//	    
//
//	    
//	    
//	    
//	    OrgEntityCirculars existingCircular = existingCircularOptional.get();
//	    if (updateMainCircularOnly != null) {
//	        existingCircular.setMainCircular(updateMainCircularOnly);
//	    } else {
//	    	 if (orgEntityCircularDto == null) {
//	             throw new ComplisutraException("Request body is missing. Cannot perform the update.");
//	         }
//		    Optional<Organisation> existingOrgOptional = organisationRepository.findById(orgEntityCircularDto.getOrgId());
//		    if (!existingOrgOptional.isPresent()) {
//		        throw new ComplisutraException("Organisation ID not found.");
//		    }
//	        // Map all fields from DTO to the entity
//	        ClazzAssembler.dtoToEntityMapping(orgEntityCircularDto, existingCircular);
//	    }
//
//	    ClazzAssembler.dtoToEntityMapping(orgEntityCircularDto, existingCircular);
//	    OrgEntityCirculars updatedCircular = orgEntityCircularsRepository.save(existingCircular);
//	    OrgEntityCircularDto result = new OrgEntityCircularDto();
//	    ClazzAssembler.persistenceObjToDto(updatedCircular, result);
//
//	    return result;
//	}

	
//	@Override
//	public List<OrgEntityCircularDto> GetOrgCircularById(Integer id, Integer yearId) throws ComplisutraException {
//
//	    // Validate input
//	    if (id == null && yearId == null) {
//	        throw new ComplisutraException("At least one of CircularId or YearId must be provided.");
//	    }
//
//	    List<OrgEntityCircularDto> result = new ArrayList<>();
//
//	    // Fetch by id if provided
//	    if (id != null) {
//	        Optional<OrgEntityCirculars> optionalCircular = orgEntityCircularsRepository.findById(id);
//	        if (!optionalCircular.isPresent()) {
//	            throw new ComplisutraException("Circular ID not found.");
//	        }
//
//	        // Convert single entity to DTO and add to result list
//	        OrgEntityCircularDto dto = new OrgEntityCircularDto();
//	        ClazzAssembler.persistenceObjToDto(optionalCircular.get(), dto);
//	        result.add(dto);
//
//	        return result; // Return single DTO wrapped in a list
//	    }
//
//	    // Fetch by yearId if id is not provided
//	    System.out.println("yearId: " + yearId);
//	    List<OrgEntityCirculars> circulars = orgEntityCircularsRepository.findByYearId(yearId);
//	    if (circulars.isEmpty()) {
//	        throw new ComplisutraException("No circulars found for the provided Year ID.");
//	    }
//
//	    // Convert list of entities to list of DTOs
//	    result = circulars.stream()
//	            .map(circular -> {
//	                OrgEntityCircularDto dto = new OrgEntityCircularDto();
//	                ClazzAssembler.persistenceObjToDto(circular, dto);
//	                return dto;
//	            })
//	            .collect(Collectors.toList());
//
//	    return result;
//	}


	
	
//	@Override
//	public Object GetOrgCircularById(Integer id, Integer yearId) throws ComplisutraException {
//
//	    // Validate input
//	    if (id == null && yearId == null) {
//	        throw new ComplisutraException("At least one of CircularId or YearId must be provided.");
//	    }
//
//	    // Fetch by id if provided
//	    if (id != null) {
//	        Optional<OrgEntityCirculars> optionalCircular = orgEntityCircularsRepository.findById(id);
//	        if (!optionalCircular.isPresent()) {
//	            throw new ComplisutraException("Circular ID not found.");
//	        }
//
//	        // Convert single entity to DTO and return as a single-element list
//	        OrgEntityCircularDto dto = new OrgEntityCircularDto();
//	        ClazzAssembler.persistenceObjToDto(optionalCircular.get(), dto);
//	        return List.of(dto); // Return a single DTO wrapped in a list
//	    }
//
//	    // Fetch by yearId if id is not provided
//	    System.out.println("yearId: " + yearId);
//	    List<OrgEntityCirculars> circulars = orgEntityCircularsRepository.findByYearId(yearId);
//	    if (circulars.isEmpty()) {
//	        throw new ComplisutraException("No circulars found for the provided Year ID.");
//	    }
//
//	    // Calculate counts for completed and pending
//	    long completeCount = circulars.stream().filter(OrgEntityCirculars::isCompleted).count();
//	    long pendingCount = circulars.size() - completeCount;
//
//	    // Convert list of entities to list of DTOs
//	    List<OrgEntityCircularDto> result = circulars.stream()
//	            .map(circular -> {
//	                OrgEntityCircularDto dto = new OrgEntityCircularDto();
//	                ClazzAssembler.persistenceObjToDto(circular, dto);
//	                return dto;
//	            })
//	            .collect(Collectors.toList());
//
//	    // Return the summary DTO for yearId case
//	    OrgCircularSummaryDto summaryDto = new OrgCircularSummaryDto();
//	    summaryDto.setTotalCount(circulars.size());
//	    summaryDto.setComplete((int) completeCount);
//	    summaryDto.setPending((int) pendingCount);
//	    summaryDto.setCirculars(result);
//
//	    return summaryDto;
//	}

	
	@Override
	public OrgCircularSummaryDto GetOrgCircularById(Integer id, Integer yearId, Integer orgId, Integer mainCircular) throws ComplisutraException {

		if (id == null && (yearId == null || orgId == null) && mainCircular == null) {
		    throw new ComplisutraException("Provide either CircularId or both YearId and OrgId or mainCircularId.");
		}


	    OrgCircularSummaryDto summaryDto = new OrgCircularSummaryDto();
	    List<OrgEntityCircularDto> result = new ArrayList<>();

	    // Fetch by id if provided
	    if (id != null) {
	        Optional<OrgEntityCirculars> optionalCircular = orgEntityCircularsRepository.findById(id);
	        if (!optionalCircular.isPresent()) {
	            throw new ComplisutraException("Circular ID not found.");
	        }

	        // Convert single entity to DTO and add to result list
	        OrgEntityCircularDto dto = new OrgEntityCircularDto();
	        ClazzAssembler.persistenceObjToDto(optionalCircular.get(), dto);
	        result.add(dto);

	        // Set summary for single circular
	        summaryDto.setTotalCount(1);
	        summaryDto.setCirculars(result);

	        return summaryDto;
	    }
	    
	    if(mainCircular != null) {
	    	 Optional<OrgEntityCirculars> optionalCircular = orgEntityCircularsRepository.findByMainCircular(mainCircular);
		        if (!optionalCircular.isPresent()) {
		            throw new ComplisutraException("Circular ID not found.");
		        }

		        // Convert single entity to DTO and add to result list
		        OrgEntityCircularDto dto = new OrgEntityCircularDto();
		        ClazzAssembler.persistenceObjToDto(optionalCircular.get(), dto);
		        result.add(dto);

		        // Set summary for single circular
		        summaryDto.setTotalCount(1);
		        summaryDto.setCirculars(result);

		        return summaryDto;
	    }

	    // Fetch by yearId if id is not provided
	    System.out.println("yearId: " + yearId);
	    List<OrgEntityCirculars> circulars = orgEntityCircularsRepository.findByYearIdAndOrgId(yearId,orgId);
	    if (circulars.isEmpty()) {
	        throw new ComplisutraException("No circulars found for the provided Year ID.");
	    }

	    // Calculate counts for completed and pending
//	    long completeCount = circulars.stream().filter(OrgEntityCirculars::isCompleted).count();
	    long completeCount = circulars.stream().filter(circular -> circular.isComplete()).count();

	    long pendingCount = circulars.size() - completeCount;

	    // Convert list of entities to list of DTOs
	    result = circulars.stream()
	            .map(circular -> {
	                OrgEntityCircularDto dto = new OrgEntityCircularDto();
	                ClazzAssembler.persistenceObjToDto(circular, dto);
	                return dto;
	            })
	            .collect(Collectors.toList());

	    // Set summary
	    summaryDto.setTotalCount(circulars.size());
	    summaryDto.setComplete((int) completeCount);
	    summaryDto.setPending((int) pendingCount);
	    summaryDto.setCirculars(result);

	    return summaryDto;
	}

	
	
	
	@Override
	public OrgObligationDto CreateOrgObligation(OrgObligationDto orgObligationDto) throws ComplisutraException {
	    // Check if the Circular ID exists
	    Optional<OrgEntityCirculars> circularTypeExists = orgEntityCircularsRepository.findByCircularId(orgObligationDto.getOrgCircularId());
	    if (!circularTypeExists.isPresent()) {
	        throw new CompletionException(new Exception("Circular Type ID not found."));
	    }

	    OrgEntityCirculars orgEntityCirculars = circularTypeExists.get();
	    OrgObligation create = new OrgObligation();
	    ClazzAssembler.dtoToEntityMapping(orgObligationDto, create);  
	    create.setEntityCircular(orgEntityCirculars);
	    create = orgObligationRepository.save(create);

	    OrgObligationDto result = new OrgObligationDto();
	    ClazzAssembler.persistenceObjToDto(create, result);  

	    return result;
	}

	
	@Override
	public OrgObligationDto UpdateOrgObligation(OrgObligationDto orgObligationDto) throws ComplisutraException {
	    // Fetch the existing obligation from the repository
	    Optional<OrgObligation> existingObligationOptional = orgObligationRepository.findById(orgObligationDto.getId());
	    if (!existingObligationOptional.isPresent()) {
	        throw new CompletionException(new Exception("Obligation ID not found."));
	    }

	    OrgObligation existingObligation = existingObligationOptional.get();
	    Optional<OrgEntityCirculars> orgEntityCircular = orgEntityCircularsRepository.findByCircularId(existingObligation.getEntityCircular().getId());

	    if (orgObligationDto.getCircularsComplianceDate() != null) {
	        existingObligation.setCircularsComplianceDate(orgObligationDto.getCircularsComplianceDate());
	    }
	    if (orgObligationDto.getCrossLinkage() != null) {
	        existingObligation.setCrossLinkage(orgObligationDto.getCrossLinkage());
	    }
	    if (orgObligationDto.getCrossLinkageCircularNumber() != null) {
	        existingObligation.setCrossLinkageCircularNumber(orgObligationDto.getCrossLinkageCircularNumber());
	    }
	    if (orgObligationDto.getCrossLinkageReference() != null) {
	        existingObligation.setCrossLinkageReference(orgObligationDto.getCrossLinkageReference());
	    }
	    if (orgObligationDto.getDateOfCircular() != null) {
	        existingObligation.setDateOfCircular(orgObligationDto.getDateOfCircular());
	    }
	    existingObligation.setDirect(orgObligationDto.isDirect());
	    existingObligation.setEntityCircular(orgEntityCircular.get());
	    if (orgObligationDto.getObligation() != null) {
	        existingObligation.setObligation(orgObligationDto.getObligation());
	    }
	    if (orgObligationDto.getRegulatoryRisk() != null) {
	        existingObligation.setRegulatoryRisk(orgObligationDto.getRegulatoryRisk());
	    }
	    if (orgObligationDto.getRiskDescription() != null) {
	        existingObligation.setRiskDescription(orgObligationDto.getRiskDescription());
	    }
	        existingObligation.setStatus(orgObligationDto.isStatus());
	    if (orgObligationDto.getSuggestiveControls() != null) {
	        existingObligation.setSuggestiveControls(orgObligationDto.getSuggestiveControls());
	    }

	    // Save the updated obligation
	    OrgObligation updatedObligation = orgObligationRepository.save(existingObligation);

	    // Map updated entity back to DTO
	    OrgObligationDto result = new OrgObligationDto();
	    ClazzAssembler.persistenceObjToDto(updatedObligation, result);

	    return result;
	}

	
//	@Override
//	public OrgObligationDto UpdateOrgObligation(OrgObligationDto orgObligationDto) throws ComplisutraException {
//	    Optional<OrgObligation> existingObligationOptional = orgObligationRepository.findById(orgObligationDto.getId());
//	    if (!existingObligationOptional.isPresent()) {
//	        throw new CompletionException(new Exception("Obligation ID not found."));
//	    }
//
//	    OrgObligation existingObligation = existingObligationOptional.get();
//
//	    ClazzAssembler.dtoToEntityMapping(orgObligationDto, existingObligation);
//
//	    OrgObligation updatedObligation = orgObligationRepository.save(existingObligation);
//
//	    OrgObligationDto result = new OrgObligationDto();
//	    ClazzAssembler.persistenceObjToDto(updatedObligation, result);
//
//	    return result;
//	}

	
	
	@Override
	public List<OrgObligationResponseDto> GetOrgObligationsByCriteria(Integer circularId, String obligationTitle, Integer obligationId) throws ComplisutraException {

	    if (circularId == null && (obligationTitle == null || obligationTitle.isEmpty()) && obligationId == null) {
	        throw new ComplisutraException("At least one of CircularId or ObligationTitle,ObligationId must be provided.");
	    }

	    List<OrgObligation> obligations;
	    if (circularId != null && obligationTitle != null && !obligationTitle.isEmpty()) {
	        obligations = orgObligationRepository.findByCircularIdAndObligationTitle(circularId, obligationTitle);
	    } else if (circularId != null) {
	        obligations = orgObligationRepository.findByCircularId(circularId);
	    } else if(obligationId != null){
//	    	obligations = orgObligationRepository.findById(obligationId);
	    	 Optional<OrgObligation> optionalObligation = orgObligationRepository.findById(obligationId);
	    	    obligations = optionalObligation.map(obligation -> {
	    	        List<OrgObligation> list = new ArrayList<>();
	    	        list.add(obligation);
	    	        return list;
	    	    }).orElse(Collections.emptyList());
	    	    for (OrgObligation obligation : obligations) {
	    	        System.out.println("Obligation: " + obligation);
	    	    }

	    }else {
	        obligations = orgObligationRepository.findByObligationTitle(obligationTitle);
	    }

	    return obligations.stream()
	        .map(obligation -> ClazzAssembler.entityToDtoMapping(obligation, new OrgObligationResponseDto()))
	        .collect(Collectors.toList());
	}
	
	@Override
	public boolean checkCircularStatus(Integer id) {
	 
		List<Object[]> checkObl = orgObligationRepository.countObligationsByStatus(id);

		 // Check if the list is empty
	    if (checkObl == null || checkObl.isEmpty()) {
	        System.out.println("checkObl is empty or null. Returning true.");
	        return true; // If no data is present, return true
	    }

	    boolean allTrue = true; // Assume all rows have `statis` as true initially

	    for (Object[] row : checkObl) {
	        Boolean statis = (Boolean) row[0];
	        Long count = (Long) row[1];

	        System.out.println("statis: " + statis + ", count: " + count);

	        // If any statis is false or null, set allTrue to false
	        if (statis == null || !statis) {
	            allTrue = false;
	        }
	    }

	    // If all rows have `statis` as true, return false; otherwise, return true
	    return !allTrue;
	}
	
	
	@Override
	public List<ParentOrgEntityDto> addEntitiesToParentOrg(ParentOrgEntityDto parentOrgEntityDto) throws ComplisutraException {
	    // Check if the parentOrgId exists in the database
	    if (!parentOrganisationRepository.existsById(parentOrgEntityDto.getParentOrgId())) {
	        throw new ComplisutraException("Parent Organization ID does not exist: " + parentOrgEntityDto.getParentOrgId());
	    }

	    List<Integer> entityIds = parentOrgEntityDto.getEntityIds();
	    List<Integer> invalidEntityIds = new ArrayList<>();
	    List<Integer> validEntityIds = new ArrayList<>();

	    // Validate each entityId
	    for (Integer entityId : entityIds) {
	        if (circularTypeRepository.existsById(entityId)) {
	            validEntityIds.add(entityId); // Add to valid list if it exists
	        } else {
	            invalidEntityIds.add(entityId); // Add to invalid list if it doesn't exist
	        }
	    }

	    // If there are invalid entity IDs, throw an exception
	    if (!invalidEntityIds.isEmpty()) {
	        throw new ComplisutraException("The following Entity IDs do not exist: " + invalidEntityIds);
	    }

	    // Process valid entity IDs
	    List<ParentOrgEntityDto> savedDtos = new ArrayList<>();
	    for (Integer entityId : validEntityIds) {
	        ParentOrgEntity entity = new ParentOrgEntity();
	        entity.setParentOrgId(parentOrgEntityDto.getParentOrgId());
	        entity.setEntityId(entityId);

	        // Save the valid entity
	        ParentOrgEntity savedEntity = parentOrgEntityRepository.save(entity);

	        // Convert to DTO and add to the result
	        ParentOrgEntityDto dto = new ParentOrgEntityDto();
	        dto.setParentOrgId(savedEntity.getParentOrgId());
	        dto.setEntityIds(List.of(savedEntity.getEntityId()));

	        savedDtos.add(dto);
	    }

	    return savedDtos;
	}
	
	
	@Override
	public List<ParentOrgEntityDto> addOrUpdateEntitiesToParentOrg(ParentOrgEntityDto parentOrgEntityDto) throws ComplisutraException {

		if (!parentOrganisationRepository.existsById(parentOrgEntityDto.getParentOrgId())) {
	        throw new ComplisutraException("Parent Organization ID does not exist: " + parentOrgEntityDto.getParentOrgId());
	    }

	    List<Organisation> orgEntities = organisationRepository.findByParentOrganisationIDAndIsActive(parentOrgEntityDto.getParentOrgId(), true);

	    // Extract organisationIDs
	    List<Integer> organisationIds = orgEntities.stream()
	            .map(Organisation::getOrganisationID)
	            .collect(Collectors.toList());

	    System.out.println("organisationIds : " + organisationIds);

	    Integer parentOrgId = parentOrgEntityDto.getParentOrgId();
	    List<Integer> newEntityIds = parentOrgEntityDto.getEntityIds();
	    List<Integer> invalidEntityIds = new ArrayList<>();
	    List<Integer> validEntityIds = new ArrayList<>();

	    // Validate each new entityId
	    for (Integer entityId : newEntityIds) {
	        if (circularTypeRepository.existsById(entityId)) {
	            validEntityIds.add(entityId);
	        } else {
	            invalidEntityIds.add(entityId);
	        }
	    }

	    // If there are invalid entity IDs, throw an exception
	    if (!invalidEntityIds.isEmpty()) {
	        throw new ComplisutraException("The following Entity IDs do not exist: " + invalidEntityIds);
	    }

	    // Retrieve the existing entities for the given parentOrgId
	    List<ParentOrgEntity> existingEntities = parentOrgEntityRepository.findByParentOrgId(parentOrgId);

	    // Extract the existing entity IDs
	    List<Integer> existingEntityIds = existingEntities.stream()
	            .map(ParentOrgEntity::getEntityId)
	            .collect(Collectors.toList());

	    // Determine which entities to add and which to remove
	    List<Integer> entitiesToAdd = validEntityIds.stream()
	            .filter(entityId -> !existingEntityIds.contains(entityId))
	            .collect(Collectors.toList());

	    List<Integer> entitiesToRemove = existingEntityIds.stream()
	            .filter(entityId -> !validEntityIds.contains(entityId))
	            .collect(Collectors.toList());

	    // Remove entities that are no longer valid
	    if (!entitiesToRemove.isEmpty()) {
	        parentOrgEntityRepository.deleteByParentOrgIdAndEntityIdIn(parentOrgId, entitiesToRemove);
	        System.out.println("entitiesToRemove"+entitiesToRemove);
	        orgEntityRepository.deleteByOrgEntityById(entitiesToRemove, organisationIds);
	    }

	    // Add new entities
	    List<ParentOrgEntityDto> savedDtos = new ArrayList<>();
	    for (Integer entityId : entitiesToAdd) {
	        ParentOrgEntity entity = new ParentOrgEntity();
	        entity.setParentOrgId(parentOrgId);
	        entity.setEntityId(entityId);

	        // Save the new entity
	        ParentOrgEntity savedEntity = parentOrgEntityRepository.save(entity);

	        // Convert to DTO and add to the result
	        ParentOrgEntityDto dto = new ParentOrgEntityDto();
	        dto.setParentOrgId(savedEntity.getParentOrgId());
	        dto.setEntityIds(List.of(savedEntity.getEntityId()));

	        savedDtos.add(dto);
	    }

	    return savedDtos;
	}

	
//	@Override
//	public List<ParentOrgEntityDto> addOrUpdateEntitiesToParentOrg(ParentOrgEntityDto parentOrgEntityDto) throws ComplisutraException {
//	    // Check if the parentOrgId exists in the database
//	    if (!parentOrganisationRepository.existsById(parentOrgEntityDto.getParentOrgId())) {
//	        throw new ComplisutraException("Parent Organization ID does not exist: " + parentOrgEntityDto.getParentOrgId());
//	    }
//	    
//	    List<Organisation> orgEntities = organisationRepository.findByParentOrganisationIDAndIsActive(parentOrgEntityDto.getParentOrgId(), true);
//
//		 // Extract organisationIDs
//		 List<Integer> organisationIds = orgEntities.stream()
//		         .map(Organisation::getOrganisationID)
//		         .collect(Collectors.toList());
//		 
//		 System.out.println("organisationIds : " + organisationIds);
//		 
//		 
////        		parentOrganisationID
//
//	    Integer parentOrgId = parentOrgEntityDto.getParentOrgId();
//	    List<Integer> newEntityIds = parentOrgEntityDto.getEntityIds();
//	    List<Integer> invalidEntityIds = new ArrayList<>();
//	    List<Integer> validEntityIds = new ArrayList<>();
//
//	    // Validate each new entityId
//	    for (Integer entityId : newEntityIds) {
//	        if (circularTypeRepository.existsById(entityId)) {
//	            validEntityIds.add(entityId);
//	        } else {
//	            invalidEntityIds.add(entityId);
//	        }
//	    }
//
//	    // If there are invalid entity IDs, throw an exception
//	    if (!invalidEntityIds.isEmpty()) {
//	        throw new ComplisutraException("The following Entity IDs do not exist: " + invalidEntityIds);
//	    }
//
//	    // Retrieve the existing entities for the given parentOrgId
//	    List<ParentOrgEntity> existingEntities = parentOrgEntityRepository.findByParentOrgId(parentOrgId);
//	    
//	    
//
//	    // Extract the existing entity IDs
//	    List<Integer> existingEntityIds = existingEntities.stream()
//	            .map(ParentOrgEntity::getEntityId)
//	            .collect(Collectors.toList());
//
//	    // Determine which entities to add and which to remove
//	    List<Integer> entitiesToAdd = validEntityIds.stream()
//	            .filter(entityId -> !existingEntityIds.contains(entityId))
//	            .collect(Collectors.toList());
//
//	    List<Integer> entitiesToRemove = existingEntityIds.stream()
//	            .filter(entityId -> !validEntityIds.contains(entityId))
//	            .collect(Collectors.toList());
//
//	    // Remove entities that are no longer valid
//	    if (!entitiesToRemove.isEmpty()) {
//	        parentOrgEntityRepository.deleteByParentOrgIdAndEntityIdIn(parentOrgId, entitiesToRemove);
//	        orgEntityRepository.deleteByOrgEntityById(entitiesToRemove,organisationIds);
//	    }
//
//	    // Add new entities
//	    List<ParentOrgEntityDto> savedDtos = new ArrayList<>();
//	    for (Integer entityId : entitiesToAdd) {
//	        ParentOrgEntity entity = new ParentOrgEntity();
//	        entity.setParentOrgId(parentOrgId);
//	        entity.setEntityId(entityId);
//
//	        // Save the new entity
//	        ParentOrgEntity savedEntity = parentOrgEntityRepository.save(entity);
//
//	        // Convert to DTO and add to the result
//	        ParentOrgEntityDto dto = new ParentOrgEntityDto();
//	        dto.setParentOrgId(savedEntity.getParentOrgId());
//	        dto.setEntityIds(List.of(savedEntity.getEntityId()));
//
//	        savedDtos.add(dto);
//	    }
//
//	    return savedDtos;
//	}




//	    @Override
//	    public List<ParentOrgEntityResponseDto> getEntitiesByParentOrg(Integer parentOrgId) throws ComplisutraException {
//	        List<ParentOrgEntity> entities = parentOrgEntityRepository.findByParentOrgId(parentOrgId);
//	        System.out.println("entities"+entities);
//	        List<ParentOrgEntityResponseDto> dtos = new ArrayList<>();
//
//	        for (ParentOrgEntity entity : entities) {
//	        	CircularType circular = circularTypeRepository.findById(entity.getEntityId())
//	        	        .orElseThrow(() -> new EntityNotFoundException("CircularType not found with id: " + entity.getEntityId()));
//	        	ParentOrgEntityResponseDto dto = new ParentOrgEntityResponseDto();
//	            dto.setParentOrgId(entity.getParentOrgId());
//	            dto.setEntityIds(entity.getEntityId());
//	            dto.setEntityName(circular.getEntityName());
//	            dtos.add(dto);
//	        }
//
//	        return dtos;
//	    }
//	    
//	    
	@Override
	public List<ParentOrgEntityResponseDto> getEntitiesByParentOrg(Integer parentOrgId) throws ComplisutraException {
	    // Fetch all entities by parentOrgId
	    List<ParentOrgEntity> entities = parentOrgEntityRepository.findByParentOrgId(parentOrgId);

	    if (entities == null || entities.isEmpty()) {
	        return Collections.emptyList(); // Return an empty list if no entities are found
	    }

	    // Extract all entity IDs from ParentOrgEntity
	    List<Integer> entityIds = entities.stream()
	            .map(ParentOrgEntity::getEntityId)
	            .collect(Collectors.toList());

	    // Fetch all CircularType entities in one query
	    List<CircularType> circularTypes = circularTypeRepository.findAllById(entityIds);

	    // Map CircularType entities by ID for faster lookup
	    Map<Integer, CircularType> circularTypeMap = circularTypes.stream()
	            .collect(Collectors.toMap(CircularType::getEntityId, circularType -> circularType));

	    // Convert ParentOrgEntity to DTO
	    List<ParentOrgEntityResponseDto> dtos = entities.stream().map(entity -> {
	        CircularType circular = circularTypeMap.get(entity.getEntityId());
	        if (circular == null) {
	            throw new EntityNotFoundException("CircularType not found with id: " + entity.getEntityId());
	        }
	        ParentOrgEntityResponseDto dto = new ParentOrgEntityResponseDto();
	        dto.setParentOrgId(entity.getParentOrgId());
	        dto.setEntityIds(entity.getEntityId());
	        dto.setEntityName(circular.getEntityName());
	        return dto;
	    }).collect(Collectors.toList());

	    return dtos;
	}

	    
	    @Override
	    public List<OrgEntityResDto> getOrgEntitiesByOrgId(Integer orgId) throws ComplisutraException {
	        // Fetch all entities for the given OrgId
	        List<OrgEntity> orgEntities = orgEntityRepository.findByOrgId(orgId);
	        
	        List<Integer> entityIds = orgEntities.stream()
		            .map(OrgEntity::getEntityId)
		            .collect(Collectors.toList());
	        List<CircularType> circularTypes = circularTypeRepository.findAllById(entityIds);

		    // Map CircularType entities by ID for faster lookup
		    Map<Integer, CircularType> circularTypeMap = circularTypes.stream()
		            .collect(Collectors.toMap(CircularType::getEntityId, circularType -> circularType));

	        // Map to DTOs
	        
	        return orgEntities.stream().map(entity -> {
	        	CircularType circular = circularTypeMap.get(entity.getEntityId());
		        if (circular == null) {
		            throw new EntityNotFoundException("CircularType not found with id: " + entity.getEntityId());
		        }
	        	OrgEntityResDto dto = new OrgEntityResDto();
	            dto.setId(entity.getId());
	            dto.setOrgId(entity.getOrgId());
	            dto.setEntityId(entity.getEntityId());
	            dto.setEntityName(circular.getEntityName());
	            dto.setDescription(circular.getDescription());
	            return dto;
	        }).collect(Collectors.toList());
	    }
	    
	    
	    @Override
	    public List<OrgEntityDto> createOrgEntities(List<OrgEntityDto> orgEntityDtos) throws ComplisutraException {
	        List<OrgEntityDto> savedDtos = new ArrayList<>();

	        for (OrgEntityDto dto : orgEntityDtos) {
	            // Validate orgId
	            if (!organisationRepository.existsById(dto.getOrgId())) {
	                throw new ComplisutraException("Organization ID does not exist: " + dto.getOrgId());
	            }

	            // Validate entityId
	            if (!circularTypeRepository.existsById(dto.getEntityId())) {
	                throw new ComplisutraException("Entity ID does not exist: " + dto.getEntityId());
	            }

	            OrgEntity orgEntity = new OrgEntity();
	            orgEntity.setOrgId(dto.getOrgId());
	            orgEntity.setEntityId(dto.getEntityId());

	            // Save to Database
	            OrgEntity savedEntity = orgEntityRepository.save(orgEntity);

	            // Map Entity to DTO
	            OrgEntityDto savedDto = new OrgEntityDto();
	            savedDto.setId(savedEntity.getId());
	            savedDto.setOrgId(savedEntity.getOrgId());
	            savedDto.setEntityId(savedEntity.getEntityId());

	            savedDtos.add(savedDto);
	        }

	        return savedDtos;
	    }


	    
	    @Override
	    public List<OrgEntityDto> createOrUpdateOrgEntities(List<OrgEntityDto> orgEntityDtos) throws ComplisutraException {
	        List<OrgEntityDto> savedDtos = new ArrayList<>();

	        if (orgEntityDtos.isEmpty()) {
	            throw new ComplisutraException("No entities provided for update.");
	        }

	        // Get the organization ID from the first DTO (assuming all DTOs have the same orgId)
	        Integer orgId = orgEntityDtos.get(0).getOrgId();

	        // Validate orgId
	        if (!organisationRepository.existsById(orgId)) {
	            throw new ComplisutraException("Organization ID does not exist: " + orgId);
	        }
	        
	        boolean onlyOrgIdReceived = orgEntityDtos.stream().allMatch(dto -> dto.getEntityId() == null);

	        if (onlyOrgIdReceived) {
	            // Delete all existing entities for this orgId
	            orgEntityRepository.deleteByOrgEntityByorgId(orgId);
	            return savedDtos; // Return empty list since all were removed
	        }


	        // Get the updated list of entityIds from the DTOs
	        List<Integer> updatedEntityIds = orgEntityDtos.stream()
	                .map(OrgEntityDto::getEntityId)
	                .collect(Collectors.toList());

	        // Validate entityIds
	        for (Integer entityId : updatedEntityIds) {
	            if (!circularTypeRepository.existsById(entityId)) {
	                throw new ComplisutraException("Entity ID does not exist: " + entityId);
	            }
	        }

	        // Retrieve the current list of entityIds for the orgId
	        List<OrgEntity> existingEntities = orgEntityRepository.findByOrgId(orgId);
	        List<Integer> existingEntityIds = existingEntities.stream()
	                .map(OrgEntity::getEntityId)
	                .collect(Collectors.toList());

	        // Determine entities to add
	        List<Integer> entitiesToAdd = updatedEntityIds.stream()
	                .filter(entityId -> !existingEntityIds.contains(entityId))
	                .collect(Collectors.toList());

	        // Determine entities to remove
	        List<Integer> entitiesToRemove = existingEntityIds.stream()
	                .filter(entityId -> !updatedEntityIds.contains(entityId))
	                .collect(Collectors.toList());

	        // Remove entities that are no longer valid
//	        if (!entitiesToRemove.isEmpty()) {
//	            orgEntityRepository.deleteByOrgEntityById(entitiesToRemove, Collections.singletonList(orgId));
//	        }
	        
	        if (!entitiesToRemove.isEmpty()) {
	            orgEntityRepository.deleteByOrgEntityByoneId(entitiesToRemove, orgId);
	        }

	        
	        // Add new entities
	        for (Integer entityId : entitiesToAdd) {
	            OrgEntity orgEntity = new OrgEntity();
	            orgEntity.setOrgId(orgId);
	            orgEntity.setEntityId(entityId);

	            OrgEntity savedEntity = orgEntityRepository.save(orgEntity);

	            // Map Entity to DTO
	            OrgEntityDto savedDto = new OrgEntityDto();
	            savedDto.setId(savedEntity.getId());
	            savedDto.setOrgId(savedEntity.getOrgId());
	            savedDto.setEntityId(savedEntity.getEntityId());

	            savedDtos.add(savedDto);
	        }

	        // Include the retained entities in the response
	        for (OrgEntity entity : existingEntities) {
	            if (updatedEntityIds.contains(entity.getEntityId())) {
	                OrgEntityDto dto = new OrgEntityDto();
	                dto.setId(entity.getId());
	                dto.setOrgId(entity.getOrgId());
	                dto.setEntityId(entity.getEntityId());
	                savedDtos.add(dto);
	            }
	        }

	        return savedDtos;
	    }

	    
	    
}
