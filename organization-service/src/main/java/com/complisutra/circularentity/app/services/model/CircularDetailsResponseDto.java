package com.complisutra.circularentity.app.services.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor

public class CircularDetailsResponseDto {
	   private CircularTypeDto entityCircular;
	   private YearDto yearOfCirculer;
	   private EntityOptionDto entityOptions;
	   private EntityCircularDto circularTypes;
	   private List<ObligationDto> obligations;
		
}
