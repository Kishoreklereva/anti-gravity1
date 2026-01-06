package com.complisutra.OrganizationEntity.app.services.model;

import java.time.LocalDate;
import java.util.Date;

import lombok.*;

@Data
public class OrgEntityCircularDto {

	private int id;
    private String fileName;
    private LocalDate circularDate;
    private String circularTitle;
    private String circularSummary;
    private LocalDate circularMandateDate;
    private String url;
    private boolean complete;
    private int year;
    private String entityName;
    private String entityOptionName;
    private String circularNumber;
    private int orgId;
    private String storedfileName;
    private int yearId;
    private int mainCircular;
}
