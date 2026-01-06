package com.complisutra.process.app.domain.repository;

import com.complisutra.process.app.domain.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttachmentRepository extends JpaRepository<Attachment,Integer> {

    List<Attachment> findByReferenceIDAndReferenceTypeAndIsActive(int referenceID, String referenceType,boolean isActive);

    Attachment findByReferenceIDAndReferenceTypeAndAttachmentPath(int referenceID, String referenceType,String attachmentPath);

}
