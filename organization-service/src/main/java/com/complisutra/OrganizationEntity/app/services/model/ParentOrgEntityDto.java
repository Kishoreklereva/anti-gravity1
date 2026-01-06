package com.complisutra.OrganizationEntity.app.services.model;

import lombok.Data;

import java.util.List;

@Data
public class ParentOrgEntityDto {
    private Integer parentOrgId; // Parent Organization ID
    private List<Integer> entityIds; // List of Entity IDs to assign
}
