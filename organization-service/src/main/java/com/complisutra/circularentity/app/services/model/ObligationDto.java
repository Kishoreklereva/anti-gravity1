package com.complisutra.circularentity.app.services.model;

import java.time.LocalDate;

import lombok.Data;

@Data

public class ObligationDto {
	private int obligationId;
    private int circularId;
    private String riskDescription;
    private String obligation;
    private String regulatoryRisk;
    private LocalDate dateOfCircular;
    private String crossLinkageReference;
    private String crossLinkageCircularNumber;
    private String suggestiveControls;
    private LocalDate circularsComplianceDate; 
}
