package com.complisutra.control.app.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ControlResponseDto extends BaseDTO {
    private int controlID;

//    private String controlCategory;

    private String controlDescription;

    private String controlOwner;

    private String controlFrequency;

    private String levelOfAutomation;

    private String levelOfDetection;

    private String levelOfReview;

    private String cosoComponent;

    private String controlNumber;

    private String riskDescription;
    private Integer riskMappingID;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

}
