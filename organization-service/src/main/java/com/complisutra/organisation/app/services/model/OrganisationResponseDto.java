package com.complisutra.organisation.app.services.model;


import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OrganisationResponseDto extends BaseDTO {
    private int organisationID;
    private String organisationName;
    private String organisationType;
    private boolean isActive;
    private int parentID;
    private int parentOrganisationID;
//    private String code ;
//    private String region;
//    private String category ;
//    private Integer size;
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
    private List<OrganisationResponseDto> children = new ArrayList<>();

}
