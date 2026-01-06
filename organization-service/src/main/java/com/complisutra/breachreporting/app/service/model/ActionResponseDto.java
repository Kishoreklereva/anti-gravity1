package com.complisutra.breachreporting.app.service.model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActionResponseDto {
    private String actionID;

    private String immediateActionTaken;

    private String correctiveActionTaken;

    private String responsiblePerson;

    private String actionDescription;


    private String followUp;

    private LocalDateTime reviewDate;

    private Boolean internalReporting;

    private Boolean externalReporting;

    private Boolean stakeHolderReporting;

    private Integer breachID;

    private String actionAttachmentPath;
}
