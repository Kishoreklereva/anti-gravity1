package com.complisutra.process.app.services.model.responseDto;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Data;

@Data
public class ConfigurationResponseDto extends BaseDTO {
    private int configurableID;
    private String configurableKey;
    private String configurableValue;
    private int parentConfigurableID;
}
