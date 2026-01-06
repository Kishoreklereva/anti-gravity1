package com.complisutra.product.app.services.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProductResponseDto extends BaseDTO {
    private int productID;
    private String productName;
    private boolean isActive;
    private String productDescription;
    private int organisationID;
    private int departmentID;
    private String productAttachmentPath;
    private String departmentName;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
