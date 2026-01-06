package com.complisutra.common.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

/**
 * @author payal bopche
 */

@Data
@AllArgsConstructor
@Schema(
        name = "ApiResponse",
        description = "Schema to hold API response information"
)
@Builder
public class ComplisutraApiResponse<T> {

    @Schema(
            description = "success representing the api executed successfully "
    )
    private boolean success;

    @Schema(
            description = "code representing the api status code"
    )
    private HttpStatus httpStatus;

    @Schema(
            description = "message representing the api success or error message"
    )
    private String message;

    @Schema(
            description = "data representing the api response"
    )
    private T data;

    @Schema(
            description = "Time representing when the service is invoked"
    )
    private LocalDateTime time = LocalDateTime.now();
}
