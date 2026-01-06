package com.complisutra.common.fileUpload.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.filestorage.FileStorageAdapter;
import com.complisutra.process.app.domain.entity.Attachment;
import com.complisutra.process.app.domain.repository.AttachmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileUploadService implements IFileUploadService {
    @Autowired
    private FileStorageAdapter fileStorageAdapter;

    @Autowired
    AttachmentRepository attachmentRepository;

    @Override
    public String storeAttachment(MultipartFile attachment) throws ComplisutraException {
        String attachmentFilePath = fileStorageAdapter.upload(attachment,attachment.getOriginalFilename());
        return attachmentFilePath;
    }

    @Override
    public boolean deleteAttachment(String file) throws ComplisutraException {
        fileStorageAdapter.deleteFile(file);
        return true;
    }

    @Override
    public ByteArrayResource downloadAttachment(String fileName) throws ComplisutraException {
        byte[] data = fileStorageAdapter.getFile(fileName);
        ByteArrayResource resource = new ByteArrayResource(data);
        return resource;
    }

    public Attachment saveAttachment(int referenceID, String referenceType, String filePath) throws ComplisutraException {
        Attachment attachment = new Attachment();
        attachment.setAttachmentPath(filePath);
        attachment.setReferenceID(referenceID);
        attachment.setReferenceType(referenceType);
        attachment.setActive(Boolean.TRUE);
        return attachmentRepository.save(attachment);
    }
}
