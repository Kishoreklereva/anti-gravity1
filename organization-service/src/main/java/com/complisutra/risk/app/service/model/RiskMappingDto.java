package com.complisutra.risk.app.service.model;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class RiskMappingDto implements Serializable {
    List<Integer> risks = new ArrayList<>(); // this could be a risk id's
    private Integer referenceID; // this could be a process id for process
    private Integer childReferenceID; // this could be sub process id for process
    private String referenceType; // this could be process or circular
}
