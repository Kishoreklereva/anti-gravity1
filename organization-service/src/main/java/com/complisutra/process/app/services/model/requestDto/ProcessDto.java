package com.complisutra.process.app.services.model.requestDto;

import com.complisutra.process.app.services.model.responseDto.ProcessStatusCountResponseDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(
        name = "Process",
        description = "Schema to hold Process  information"
)
public class ProcessDto implements Serializable {

    @Schema(
            description = "process ID ", example = "0"
    )
    private int processID;

    @NotEmpty(message = "Process  name can not be a null or empty")
    @Pattern(
       		regexp = "^[a-zA-Z0-9.,\\s\"'-@#&$%()!*]+$",
            message = "Process name can only contain letters, digits, fullStop, commas,percent,hyphen,single and double quotes and spaces"
    )
    @Schema(
            description = "process Name ", example = "ABC Process"
    )
    private String processName;

    @Schema(
            description = "Organisation ID", example = "0"
    )
    private int organisationID;

    @Schema(
            description = "DeptID", example = "0"
    )
    private int departmentID;

    @Schema(
            description = "Circular ID", example = "0"
    )
    private int circularID;


    @Schema(
            description = "Process Owner", example = "Abc"
    )
    private String process_owner;

    @Schema(
            description = "Process Serial No", example = ""
    )
    private String processSerialNo;


    @Schema(
            description = "status", example = "DRAFT"
    )
    private String status;

//    @NotEmpty(message = "Notes can not be a null or empty")
    @Schema(
            description = "Delta Notes on process", example = "process remarks"
    )
    private String deltaNotes;

//    @NotEmpty(message = "Notes can not be a null or empty")
    @Schema(
            description = "Approver Notes on process", example = "process remarks"
    )
    private String approverNotes;

    @NotEmpty(message = "level1 basel business line can not be a null or empty")
    @Schema(
            description = "level1 basel business line", example = "business line"
    )
    private String level1_basel_business_line;

//    @NotEmpty(message = "level2 basel business line can not be a null or empty")
    @Schema(
            description = "level2 basel business line", example = "business line level"
    )
    private String level2_basel_business_line;


    @Schema(
            description = "parentProcessID", example = "0"
    )
    private int parentProcessID;

    @Schema(
            description = "product Name ", example = "ABC Product"
    )
    private String productName;
    @Schema(
            description = "organisation Name ", example = "ABC organisationName"
    )
    private String organisationName;


    private List<SubProcessDto> subProcessList;

    List<String> attachmentPath = new ArrayList<>();
    List<Integer> products= new ArrayList<>();
    private List<ProcessStatusCountResponseDto> statusCounts;
    List<ProcessVersionDto> processVersionList;

}
