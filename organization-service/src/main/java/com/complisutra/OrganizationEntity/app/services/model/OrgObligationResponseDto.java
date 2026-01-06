package com.complisutra.OrganizationEntity.app.services.model;

import java.time.LocalDate;

import lombok.*;

@Data
public class OrgObligationResponseDto {
	private int id;
    private String obligation;
    private boolean direct;
    private String crossLinkage;
    private String riskDescription;
    private String regulatoryRisk;
    private String dateOfCircular;
    private String crossLinkageReference;
    private String crossLinkageCircularNumber;
    private String suggestiveControls;
    private String circularsComplianceDate;
    private boolean status;
    private int circularId;
}
