package com.complisutra.assessment.selfcertification.app.services.model.requestDto;
import lombok.Data;

@Data
public class SelfCertificationControlDto {
    private int controlID;
    private String controlDescription;
    private String controlOwner;
    private String controlNumber;
}
