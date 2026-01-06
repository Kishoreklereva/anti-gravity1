package com.complisutra.circularentity.app.services;

import java.io.InputStream;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletionException;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.complisutra.circularentity.app.services.model.CircularData;
import com.complisutra.circularentity.app.services.model.CircularDetailsResponseDto;
import com.complisutra.circularentity.app.services.model.CircularTypeDto;
import com.complisutra.circularentity.app.services.model.EntityCircularDto;
import com.complisutra.circularentity.app.services.model.EntityOptionDto;
import com.complisutra.circularentity.app.services.model.ObligationDto;
import com.complisutra.circularentity.app.services.model.YearDto;
import com.complisutra.common.exception.ComplisutraException;


public interface ICircularEntityService {
	CircularDetailsResponseDto createCircularEntity(CircularDetailsResponseDto entityCircularDto) throws ComplisutraException;
	
	CircularTypeDto createCircularType(CircularTypeDto circularTypeDto)throws ComplisutraException;
	
	EntityOptionDto createCircularTypeMenu(EntityOptionDto entityOptionDto)throws ComplisutraException;
	
	 List<CircularTypeDto> fetchCircularType(String entityName)throws ComplisutraException;
	 
	  List<EntityOptionDto> fetchMenu(Integer circularTypeId, String optionName) throws ComplisutraException;

	 YearDto createYear(YearDto yearDto)throws ComplisutraException;
	 
	 List<YearDto> fetchYear(Integer optionId)throws ComplisutraException;
	 
	 EntityCircularDto createCircular(EntityCircularDto entityCircularDto)throws ComplisutraException;
	 
	 List<EntityCircularDto> fetchCirculars(Integer year, String circularName)throws ComplisutraException;
	 

	List<ObligationDto> createObligations(Integer circularId, List<ObligationDto> obligationDtos)
			throws ComplisutraException;

	List<CircularData> extractCircularData(MultipartFile file) throws CompletionException;

	List<CircularData> bulkEntityUpload(MultipartFile inputStream) throws ComplisutraException;
	 
}

