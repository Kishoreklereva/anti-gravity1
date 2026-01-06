package com.complisutra.common.fileUpload.service;

import com.complisutra.common.exception.ComplisutraException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.multipart.MultipartFile;

public interface IFileUploadService {
    String storeAttachment(MultipartFile attachment) throws ComplisutraException;

    ByteArrayResource downloadAttachment(String file) throws ComplisutraException;

    boolean deleteAttachment(String file) throws ComplisutraException;

}
