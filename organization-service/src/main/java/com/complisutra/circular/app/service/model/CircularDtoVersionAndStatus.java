package com.complisutra.circular.app.service.model;

import com.complisutra.process.app.services.model.requestDto.ProcessVersionDto;
import com.complisutra.process.app.services.model.requestDto.SubProcessDto;
import com.complisutra.process.app.services.model.responseDto.ProcessStatusCountResponseDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class CircularDtoVersionAndStatus implements Serializable {
    private String circularName;
    private int groupCircularID;
    private int circularID;
    private boolean isActive;
    private String externalRegulations;
    private String briefAboutIt;
    private String issuingAuthority;
    private String circularNo;
    private String circularSerialNo;
    private String internalPolicy;
    private String  circularStatus;
    private int organisationID;
//    private int departmentID;
    private String newCircularDate;
    private int parentCircularID;
    private String creatorNotes;
    private String validatorNotes;
    private String organisationName;
//    private String departmentName;
    List<Integer> products= new ArrayList<>();
    List<CircularVersionDto> circularVersionDtos;
    private List<RegulationDto> regulations;
    List<String> attachmentPath = new ArrayList<>();
    private List<ProcessStatusCountResponseDto> statusCounts;

}