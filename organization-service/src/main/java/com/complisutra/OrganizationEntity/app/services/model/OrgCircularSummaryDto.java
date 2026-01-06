package com.complisutra.OrganizationEntity.app.services.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrgCircularSummaryDto {
    private int totalCount;
    private int pending;
    private int complete;
    private List<OrgEntityCircularDto> circulars = new ArrayList<>();
}
