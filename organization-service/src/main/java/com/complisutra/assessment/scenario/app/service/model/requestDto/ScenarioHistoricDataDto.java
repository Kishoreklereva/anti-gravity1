package com.complisutra.assessment.scenario.app.service.model.requestDto;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;
@Data

public class ScenarioHistoricDataDto extends BaseDTO {

    private int scenarioHistoricDataID;
    @Schema(
            description = "independent Variable X", example = "4000"
    )
    private BigDecimal independentVariableX;
    @Schema(
            description = "Dependent Variable X", example = "4000"
    )
    private BigDecimal dependentVariableY;
    @Schema(
            description = "unit", example = "percent"
    )
    private String unit;
    @Schema(
            description = "type", example = "internal"
    )
    private String type;
    private int scenarioID;
}
