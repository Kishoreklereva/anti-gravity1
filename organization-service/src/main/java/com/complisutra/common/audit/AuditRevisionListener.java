package com.complisutra.common.audit;

import com.complisutra.authentication.model.ComplisutraUserDetails;
import com.complisutra.common.util.ComplisutraUtil;
import org.hibernate.envers.RevisionListener;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuditRevisionListener implements RevisionListener {
    @Override
    public void newRevision(Object o) {
        AuditRevisionEntity auditRevisionEntity = (AuditRevisionEntity) o;
        ComplisutraUserDetails userDetails = ComplisutraUtil.currentLoginUser.get();
        auditRevisionEntity.setUserID(userDetails != null ? userDetails.getUsername() : "SYSTEM");
    }
}
