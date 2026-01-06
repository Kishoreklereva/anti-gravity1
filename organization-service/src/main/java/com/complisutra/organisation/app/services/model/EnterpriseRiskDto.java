package com.complisutra.organisation.app.services.model;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class EnterpriseRiskDto {

    private Integer revenue;

    private Integer expenditure;

    private Integer marketShare;

    private Integer technology;

    private Integer peopleAndProcess;

    private Integer legalAndRegulatory;

    private Integer externalComplications;

    private Integer marketAndReputation;

    private Integer estimateOfChanceOnEnterpriseImpact;

    private Integer totalEnterpriseRisk;

    private Integer totalEnterpriseImpact;

    private String interpretation;
}
