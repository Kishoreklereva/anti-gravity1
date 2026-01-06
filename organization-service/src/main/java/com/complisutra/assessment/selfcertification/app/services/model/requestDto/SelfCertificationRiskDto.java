package com.complisutra.assessment.selfcertification.app.services.model.requestDto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class SelfCertificationRiskDto {
    private Integer selfCertificationMatrixRiskID;
    private Integer riskID;
    private Integer circularID;
    private Integer breachID;
    private String riskDescription;
    private String riskOwner;
    private String riskNumber;
    private int selfCertificationMatrixID;
    private String selfCertificationRating;
    private List<SelfCertificationControlDto> controls = new ArrayList<>();

}
