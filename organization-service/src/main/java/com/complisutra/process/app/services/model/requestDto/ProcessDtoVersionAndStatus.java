package com.complisutra.process.app.services.model.requestDto;

import com.complisutra.common.fileUpload.model.BaseDTO;
import com.complisutra.process.app.services.model.responseDto.ProcessStatusCountResponseDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(
        name = "Process",
        description = "Schema to hold Process  information"
)
public class ProcessDtoVersionAndStatus extends BaseDTO {

        @Schema(
                description = "process ID ", example = "0"
        )
        private int processID;

        @NotEmpty(message = "Process  name can not be a null or empty")
        @Schema(
                description = "process Name ", example = "ABC Process"
        )
        private String processName;

        @Schema(
                description = "Organisation ID", example = "0"
        )
        private int organisationID;
        private int departmentID;
        private String departmentName;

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

        @Schema(
                description = "Delta Notes on process", example = "process remarks"
        )
        private String deltaNotes;

        @Schema(
                description = "Approver Notes on process", example = "process remarks"
        )
        private String approverNotes;

        @Schema(
                description = "level1 basel business line", example = "business line"
        )
        private String level1_basel_business_line;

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
        List<ProcessVersionDto> processVersionList;
        private List<ProcessStatusCountResponseDto> statusCounts;
        //    List<String> processSerialNos = new ArrayList<>();


}
