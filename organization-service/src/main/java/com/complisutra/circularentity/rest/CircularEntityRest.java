package com.complisutra.circularentity.rest;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletionException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.complisutra.circularentity.app.services.CircularEntityService;
import com.complisutra.circularentity.app.services.model.CircularData;
import com.complisutra.circularentity.app.services.model.CircularDetailsResponseDto;
import com.complisutra.circularentity.app.services.model.CircularTypeDto;
import com.complisutra.circularentity.app.services.model.CreateObligationsRequest;
import com.complisutra.circularentity.app.services.model.EntityCircularDto;
import com.complisutra.circularentity.app.services.model.EntityOptionDto;
import com.complisutra.circularentity.app.services.model.ObligationDto;
import com.complisutra.circularentity.app.services.model.YearDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil; // Assuming this is where your utility is located

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;


@RestController
@SecurityRequirement(name = "complisutraapi")
@EnableMethodSecurity
@CrossOrigin(origins = "*", allowedHeaders = "*")

public class CircularEntityRest implements ICircularEntityRest {

    // Inject CircularEntityService
    @Autowired
    private CircularEntityService circularEntityService;

    
//    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CIRCULAR_CREATOR')")
    @PostMapping("/createCircularEntity")
    @Override
    public ResponseEntity<ComplisutraApiResponse> createCircularEntity(
            @Valid @RequestBody CircularDetailsResponseDto circularDetailsResponseDto) throws ComplisutraException {

        // Call the service method to create the circular entity
        CircularDetailsResponseDto savedCircularDto = circularEntityService.createCircularEntity(circularDetailsResponseDto);

        // Build and return the response
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Circular is Created!!")
                        .data(savedCircularDto)
                        .build());
    }
    
    @PostMapping("/bulkEntityCreate")
    @Override
    public ResponseEntity<ComplisutraApiResponse> bulkEntityCreate(@Valid MultipartFile file)throws ComplisutraException {
    	List<CircularData> circularDataList = circularEntityService.bulkEntityUpload(file);
    	return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Circular is Created!!")
                        .data(circularDataList)
                        .build());
    
    }
    
    @PostMapping("/createCircularType")
    @Override
    public ResponseEntity<ComplisutraApiResponse> createCircularType(@Valid @RequestBody CircularTypeDto circularTypeDto)throws ComplisutraException{
    	CircularTypeDto savedData = circularEntityService.createCircularType(circularTypeDto);
    	return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
    			.body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Circular is Created!!")
                        .data(savedData)
                        .build());
    }
    
    @GetMapping("/fetchCircularType")
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchCircularType(String entityName) throws ComplisutraException {
    	
//         Call the service method to create the circular entity
        List<CircularTypeDto> fetch = circularEntityService.fetchCircularType(entityName);

        // Build and return the response
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Succesfully get the Entity list")
                        .data(fetch)
                        .build());
    }
    
    @GetMapping("/fetchMenus")
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchMenus(@RequestParam("circularTypeId") Integer circularTypeId, 
            @RequestParam(value = "optionName", required = false) String optionName) throws ComplisutraException {
        List<EntityOptionDto> fetchs = circularEntityService.fetchMenu(circularTypeId,optionName);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Successfully retrieved the Entity list")
                        .data(fetchs)
                        .build());
    }


	@Override
	public ResponseEntity<ComplisutraApiResponse> createCircularTypeMenu(@Valid EntityOptionDto entityOptionDto)
			throws ComplisutraException {
        EntityOptionDto Menucreate = circularEntityService.createCircularTypeMenu(entityOptionDto);

		return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Successfully retrieved the Entity list")
                        .data(Menucreate)
                        .build());
	}
	
	@Override
	public ResponseEntity<ComplisutraApiResponse> createYear(@Valid YearDto yearDto) throws ComplisutraException{
	   YearDto years= circularEntityService.createYear(yearDto);
	   
	   return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
			   .body(ComplisutraApiResponse.builder()
					   .success(Boolean.TRUE)
                       .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                       .message("Successfully created the year")
                       .data(years)
                       .build());
	}
	
	@Override
	public ResponseEntity<ComplisutraApiResponse> fetchYear(Integer optionId)throws ComplisutraException{
	     List<YearDto> fetchyear = circularEntityService.fetchYear(optionId);
	     return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	                .body(ComplisutraApiResponse.builder()
	                        .success(Boolean.TRUE)
	                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	                        .message("Successfully retrieved the year list")
	                        .data(fetchyear)
	                        .build());
	}
	
	@Override 
	public ResponseEntity<ComplisutraApiResponse> createCircular(EntityCircularDto entityCircularDto)throws ComplisutraException{
		EntityCircularDto circular = circularEntityService.createCircular(entityCircularDto);
		return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder()
                        .success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Successfully retrieved the year list")
                        .data(circular)
                        .build());
	}
	
	@Override
	public ResponseEntity<ComplisutraApiResponse> fetchCirculars(Integer year, String circularName)throws ComplisutraException{
		   List<EntityCircularDto> fetchCircular = circularEntityService.fetchCirculars(year,circularName);
		     return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
		                .body(ComplisutraApiResponse.builder()
		                        .success(Boolean.TRUE)
		                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
		                        .message("Successfully retrieved the Circulars List")
		                        .data(fetchCircular)
		                        .build());	
		     }
	
	@Override
	public ResponseEntity<ComplisutraApiResponse> createObligations(CreateObligationsRequest request)throws ComplisutraException{
		
		 List<ObligationDto> create = circularEntityService.createObligations(request.getCircularId(), request.getObligationDtos());
	     return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	                .body(ComplisutraApiResponse.builder()
	                        .success(Boolean.TRUE)
	                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
	                        .message("Successfully created the obligation")
	                        .data(create)
	                        .build());	
	}


	@Override
	public ResponseEntity<ComplisutraApiResponse> extractCircularData(MultipartFile file)
			throws ComplisutraException {
		 long fileSize = file.getSize();
		    System.out.println("fileSize "+ fileSize);

			List<CircularData> circularDataList = circularEntityService.extractCircularData(file);
			 return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
		                .body(ComplisutraApiResponse.builder()
		                        .success(Boolean.TRUE)
		                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
		                        .message("Successfully created the obligation")
		                        .data(circularDataList)
		                        .build());	
		
	         
	}
	
	
    
}