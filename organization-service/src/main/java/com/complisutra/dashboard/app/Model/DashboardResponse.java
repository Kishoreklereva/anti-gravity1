package com.complisutra.dashboard.app.Model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DashboardResponse {

    private List<ResidualRisks> rcsaResidualRisks;

    private List<ResidualRisks> craResidualRisks;

    private BigDecimal rcsaHealthIndex;

    private BigDecimal craHealthIndex;

    private List<LabelValue> processes;

    private List<LabelValue> circulars;

    private List<LabelValue> incidents;

    private List<LabelValue> breachReportings;

    private List<LabelValue> selfCertifications;

    private OrganisationInterpretation organisationInterpretation;

}
