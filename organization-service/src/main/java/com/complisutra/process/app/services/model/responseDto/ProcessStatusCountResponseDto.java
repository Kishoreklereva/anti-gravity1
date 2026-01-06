package com.complisutra.process.app.services.model.responseDto;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Data;

@Data
public class ProcessStatusCountResponseDto extends BaseDTO {
    private String status;
    private Long count;
}
