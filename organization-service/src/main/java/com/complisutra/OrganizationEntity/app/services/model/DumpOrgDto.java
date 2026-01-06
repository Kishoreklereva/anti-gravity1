package com.complisutra.OrganizationEntity.app.services.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.complisutra.circularentity.app.services.model.ObligationDto;

import lombok.*;

@Data
public class DumpOrgDto {
	private Integer circularId;
    private Integer yearId;
    private String circularName;
    private Boolean status;
    private LocalDate circularDate;
    private String description;
    private LocalDate mandateDate;
    private String url;
    private String circularNumber;
    private String fileName;
    private String storedFilename;
    private String createdAt;
    private String updatedAt;
    private Integer year;
    private String entityName;
    private String optionName;
    private List<ObligationDto> obligation = new ArrayList<>();

    
}
