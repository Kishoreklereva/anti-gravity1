package com.complisutra.process.app.services.model.responseDto;

import com.complisutra.process.app.services.model.requestDto.SubProcessDto;
import lombok.Data;

import java.util.List;

@Data
public class ProcessNamesResponseDto {
    private Integer processID;
    private String processName;
    private List<SubProcessDto> subProcessList;
}
