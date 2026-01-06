package com.complisutra.breachreporting.app.service.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(
        name = "Action",
        description = "Schema to hold action information"
)
public class ActionDto {
    @Schema(
            description = "action ID ", example = "0"
    )
    private Integer actionID;

    private String immediateActionTaken;
    private String correctiveActionTaken;
    @Schema(
            description = "breach owner", example = "ABC"
    )
    private String responsiblePerson;

    @Schema(
            description = "", example = "ABC"
    )
    private LocalDateTime reviewDate;

//    @Schema(
//            description = "internal Business Line", example = "ABC"
//    )
//    private String internalBusinessLine;


//    private String followUp;



    private Boolean internalReporting;
    private Boolean externalReporting;

    private Boolean stakeHolderReporting;

    @Schema(
            description = "internal Business Line", example = "ABC"
    )
    private String actionDescription;

    @Schema(
            description = "breach id", example = "1"
    )
    private Integer breachID;

    @Schema(
            description = "Action attachment path ", example = "username_11_08_2029_abc.png"
    )
    private String actionAttachmentPath;
}
