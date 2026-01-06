package com.complisutra.theme.app.services.model;


import com.complisutra.common.fileUpload.model.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
@Schema( name = "Theme",
        description = "Schema to hold Theme information")
public class ThemeDto extends BaseDTO {

    @Schema(
            description = "Theme ID", example = "0"
    )
    private int themeID;


    @NotEmpty(message = "Theme name can not be a null or empty")
    @Schema(
            description = "Theme Name", example = "ABC Theme"
    )
    private String themeName;


    @Schema(
            description = "active or inactive Theme", example = "false"
    )
    private boolean isActive;


    //    @NotEmpty(message = "Theme description can not be a null or empty")
    @Schema(
            description = "Theme Description", example = "Theme description"
    )
    private String themeDescription;

}
