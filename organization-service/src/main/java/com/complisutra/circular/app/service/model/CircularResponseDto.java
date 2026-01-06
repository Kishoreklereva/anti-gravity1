package com.complisutra.circular.app.service.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class CircularResponseDto {
    private int circularID;

    private String circularName;

    private int groupCircularID;

    private boolean isActive;

    private String externalRegulations;

    private String briefAboutIt;

    private String issuingAuthority;

    private String circularNo;

    private String internalPolicy;
    private String  circularStatus;

    private int organisationID;
    private String newCircularDate;

    private List<RegulationDto> regulations;

    List<String> attachmentPath = new ArrayList<>();

    private int parentCircularID;

    private String creatorNotes;

    private String validatorNotes;
    private String circularSerialNo;
    private String productName;
    private String organisationName;
    private int departmentID;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    //    private String departmentName;
    List<Integer> products= new ArrayList<>();
}
