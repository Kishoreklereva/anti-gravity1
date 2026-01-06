package com.complisutra.common.token.service.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Token  extends BaseDTO {
    private String token;
}
