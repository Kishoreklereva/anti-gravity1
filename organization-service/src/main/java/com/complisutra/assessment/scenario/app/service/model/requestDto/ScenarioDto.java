package com.complisutra.assessment.scenario.app.service.model.requestDto;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(
        name = "Scenario",
        description = "Schema to hold Scenario  information"
)
public class ScenarioDto extends BaseDTO {
    @Schema(
            description = "scenario ID ", example = "0"
    )
    private int scenarioID;
    @NotEmpty(message = "scenario Description can not be a null or empty")
    @Schema(
            description = "scenario Description", example = "ABC scenario Description"
    )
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

    private String assesserNotes;
    private String approverNotes;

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

    private BigDecimal nonStatisticalAnalysisPredictedLoss;

    private String  creatorNotes;

    private String rejectorNotes;

//    @NotEmpty(message = "diversification OverAll Risk can not be a null or empty")
//    @Schema(
//            description = "diversification OverAll Risk ", example = "20"
//    )
    private BigDecimal diversificationOverAllRisk;
    private String status;
    private int organisationID;

    private List<ScenarioHistoricDataDto> scenarioHistoricDataDtos;
}
