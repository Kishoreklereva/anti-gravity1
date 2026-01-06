package com.complisutra.common.fileUpload.rest;


import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(
            name=" REST APIs for Data in Complisutra",
            description = " REST APIs in Complisutra "
    )
    @RequestMapping(path="${complisutra.api.url}/v1/data", produces = {MediaType.APPLICATION_JSON_VALUE})
    @Validated
    public interface IFileUploadRest {
        @Operation(
                summary = "save Attachment  API",
                description = "REST API to upload attachment"
        )
        @ApiResponses({
                @ApiResponse(
                        responseCode = "200",
                        description = "HTTP Status OK"
                ),
                @ApiResponse(
                        responseCode = "417",
                        description = "Expectation Failed"
                ),
                @ApiResponse(
                        responseCode = "500",
                        description = "HTTP Status Internal Server Error",
                        content = @Content(
                                schema = @Schema(implementation = ComplisutraErrorResponse.class)
                        )
                )
        }
        )
    @PostMapping(value = "/saveAttachment",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ComplisutraApiResponse> saveAttachment(@RequestPart("attachment") MultipartFile attachment) throws ComplisutraException;

    @DeleteMapping("/deleteFile")
    public ResponseEntity<ComplisutraApiResponse> deleteFile(@RequestParam String file)  throws ComplisutraException;

    @GetMapping("/downloadFile")
    public ResponseEntity<ByteArrayResource> downloadFile(@RequestParam String file)  throws ComplisutraException;


}
