package com.complisutra.circularentity.app.services.model;

import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

@Data

public class EntityCircularDto {
	    private int circularId;
	    private int yearId;
	    private String circularName;
	    private boolean status;
	    private LocalDate circularDate;
	    private String description;
	    private LocalDate mandateDate;
	    private String url;
	    private String circularNumber;
	    private String fileName;
//	    private String crossLinkage;
	    private String storedfilename;
}
