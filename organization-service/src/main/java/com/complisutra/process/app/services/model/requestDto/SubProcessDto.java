package com.complisutra.process.app.services.model.requestDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(
        name = "SubProcess",
        description = "Schema to hold SubProcess  information"
)
public class SubProcessDto implements Serializable {

    @Schema(
            description = "subProcess ID ", example = "0"
    )
    private int subProcessID;

    @Schema(
            description = "subProcessName", example = "ABC SubProcess"
    )
    private String subProcessName;

    @Schema(
            description = "subProcessOwner", example = "ABC subProcessOwner"
    )
    private String subProcessOwner;

    @Schema(
            description = "notes", example = "ABC SubProcess"
    )
    private String notes;

    List<String> attachmentPath = new ArrayList<>();

}
