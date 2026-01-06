package com.complisutra.assessment.scenario.app.service.model.responseDto;

import com.complisutra.assessment.scenario.app.service.model.requestDto.ScenarioHistoricDataDto;
import jakarta.persistence.Column;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ScenarioResponseDto {
    private int scenarioID;
    private int organisationID;
    private String scenarioDescription;
    private String causesLevel1;

    private String causesLevel2;
    private String effect;

    private String control;

    private String mitigityAction;

    private String riskEventTypeLevel1;

    private String riskEventTypeLevel2;

    private String riskEventTypeLevel3;

    private String businessLineLevel1;

    private String businessLineLevel2;

    private String scenarioSerialNo;
    private BigDecimal corporateFinance;

    private BigDecimal tradingAndSales;

    private BigDecimal retailBanking;

    private BigDecimal commercialBanking;

    private BigDecimal paymentAndSettlement;

    private BigDecimal agencyServices;

    private BigDecimal assetManagement;

    private BigDecimal retailBrokerage;

    private Integer chanceOfOccurance;

    private Integer timeDuration;

    private Integer qualitatively;

    private Integer financialBusinessLoss;

    private Integer operationalDistruption;

    private Integer regulatoryPenalty;

    private Integer reputationalBrandImpact;
    private BigDecimal diversificationOverAllRisk;

    private BigDecimal nonStatisticalAnalysisPredictedLoss;

    private String status;
    private String  creatorNotes;
    private String assesserNotes;
    private String approverNotes;
    private String rejectorNotes;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    private List<ScenarioHistoricDataDto> scenarioHistoricDataDtos;
}
