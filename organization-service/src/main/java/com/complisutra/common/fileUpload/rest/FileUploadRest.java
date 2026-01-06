package com.complisutra.common.fileUpload.rest;

import com.complisutra.common.fileUpload.service.FileUploadService;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
public class FileUploadRest implements IFileUploadRest {

    @Autowired
    private FileUploadService dataService;
    @Override
    public ResponseEntity<ComplisutraApiResponse> saveAttachment(MultipartFile attachment) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(dataService.storeAttachment(attachment))
                        .build());
    }
    @Override
    public ResponseEntity<ComplisutraApiResponse> deleteFile(String file) throws ComplisutraException {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                            .message("Process is  In-Active")
                            .httpStatus(HttpStatus.OK)
                            .data(dataService.deleteAttachment(file))
                            .build());
        }

    @Override
    public ResponseEntity<ByteArrayResource> downloadFile(String file) throws ComplisutraException {
        return ResponseEntity
                .ok()
                .header("Content-type", "application/octet-stream")
                .header("Content-disposition", "attachment; filename=\"" + file + "\"")
                .body(dataService.downloadAttachment(file));

    }
}
