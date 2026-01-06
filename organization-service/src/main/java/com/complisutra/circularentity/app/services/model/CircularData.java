package com.complisutra.circularentity.app.services.model;

import java.util.List;

import com.complisutra.circularentity.app.domain.entity.Obligation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class CircularData {
	
	    private String fileName;
	    private String year;
	    private String circularNumber;
	    private String circularDate;
	    private String circularTitle;
	    private List<Obligation> obligation;
	    private String circularSummary;
	    private String circularMandateDate;

}
