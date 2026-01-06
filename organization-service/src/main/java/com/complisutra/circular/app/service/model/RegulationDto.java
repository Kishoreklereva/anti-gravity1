package com.complisutra.circular.app.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(name = "Regulation",
        description = "Schema to  hold Regulation information")

public class RegulationDto extends BaseDTO {

    @Schema(
            description = "regulation Id", example = "0"
    )
    private int regulationID;

    /*    @NotNull(message = "Circular id can not be a null")
    @Schema(
            description = "Circular Id", example = "0"
    )*/


    @NotEmpty(message = "Regulation description can not be a Empty")
    @Schema(
            description = "Regulation description", example = "ABC description"
    )
    private String regulationDescription;

    @Schema(
            description = "active or inactive Circular", example = "false"
    )
    private boolean isActive;

//    List<String> attachmentPath = new ArrayList<>();



}
