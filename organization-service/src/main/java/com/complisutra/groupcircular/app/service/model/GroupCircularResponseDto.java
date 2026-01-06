package com.complisutra.groupcircular.app.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Data;

@Data
public class GroupCircularResponseDto extends BaseDTO {

    private int groupCircularID;

    private String groupCircularName;

    private String groupCircularDescription;

    private String commentsOnItsApplicabilityToBusiness;

    private String legalImplicationsInCaseOfNonCompliance;

    private String amountOfFinancialPenaltiesOnNonCompliance;

    private int themeID;

    private String themeName;

    private String scope;
    private boolean isMandatory;

    private int organisationID;
    private int departmentID;

    private String  organisationName;
    private String  departmentName;
}
