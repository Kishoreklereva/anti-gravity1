package com.complisutra.krikci.app.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(name = "kri",
        description = "Schema to hold Kri information")
public class KriDto extends BaseDTO {
    private int kriID;
    private String description;
    private String owner;
    private Integer departmentID;
    private Integer organisationID;
    private String type;
    private String riskCategory;
    private Integer riskID;
    private Integer circularID;
    private Integer regulationID;
    private Integer processID;
    private Integer subProcessID;
    private String unit;
    private Integer value;
    private String currency;
    private String frequency;
    @Schema(
            description = "min value", example = "9"
    )
//    @Pattern(
//            regexp = "^[0-9.]+$",
//            message = "min value can only contain digits"
//    )
    private Integer minValue;
    @Schema(
            description = "max value", example = "9"
    )
//    @Pattern(
//            regexp = "^[0-9.]+$",
//            message = "max value can only contain digits"
//    )
    private Integer maxValue;
    @Schema(
            description = "inner Threshold", example = "9"
    )
//    @Pattern(
//            regexp = "^[0-9.]+$",
//            message = "inner threshold can only contain digits"
//    )
    private Integer innerThreshold;
    @Schema(
            description = "outer Threshold", example = "9"
    )
//    @Pattern(
//            regexp = "^[0-9.]+$",
//            message = "outer threshold can only contain digits"
//    )
    private Integer outerThreshold;
    @Schema(
            description = "kri value", example = "9"
    )

    private Integer kriValue;
    @Schema(
            description = "kri Value Indicator", example = "9"
    )
//    @Pattern(
//            regexp = "^[0-9.]+$",
//            message = "kri value indicator can only contain digits"
//    )
    private String kriValueIndicator;
    private String executionProcess;
    private String interpretation;
    private String legend;
    private String trend;
    private String comment;
    private String accepterRejectComment;
    private String approverRejectComment;
    private String status;

}
