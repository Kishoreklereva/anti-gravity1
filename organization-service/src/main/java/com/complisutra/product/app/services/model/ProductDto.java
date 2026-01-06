package com.complisutra.product.app.services.model;

import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema( name = "Product",
        description = "Schema to hold Product information")

public class ProductDto extends BaseDTO {
    @Schema(
            description = "Product ID", example = "0"
    )
    private int productID;

    @NotEmpty(message = "Product name can not be a null or empty")
    @Pattern(
       		regexp = "^[a-zA-Z0-9.,\\s\"'-@#&$%()!*]+$",
            message = "Product name can only contain letters, digits, fullStop, commas, and spaces")
    @Schema(
            description = "Product Name", example = "ABC product"
    )
    private String productName;

    @Schema(
            description = "active or inactive Product", example = "false"
    )
    private boolean isActive;

//    @NotEmpty(message = "Product description can not be a null or empty")
    @Schema(
            description = "Product Description", example = "Product description"
    )
    @Pattern(
       		regexp = "^[a-zA-Z0-9.,\\s\"'-@#&$%()!*]+$",
            message = "Product Description name can only contain letters, digits, fullStop, commas, and spaces"
    )
    private String productDescription;

    @NotNull(message = "Organisation id can not be a null")
    @Schema(
            description = "Organisation  for User", example = "1"
    )
    private int organisationID;


    @NotNull(message = "department id can not be a null")
    @Schema(
            description = "department  for User", example = "1"
    )
    private int departmentID;                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           ;

    @Schema(
            description = "Product attachment path ", example = "username_11_08_2029_abc.png"
    )
    private String productAttachmentPath;


}
