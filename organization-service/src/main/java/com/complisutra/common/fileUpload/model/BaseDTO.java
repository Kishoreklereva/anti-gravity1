package com.complisutra.common.fileUpload.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data

public class BaseDTO implements Serializable {
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

}
