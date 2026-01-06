package com.complisutra.common.audit;

import com.complisutra.authentication.model.ComplisutraUserDetails;
import com.complisutra.common.util.ComplisutraUtil;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;
/**
 * @author payal bopche
 */


@Component("complisutraAuditAware")
public class ComplisutraAuditAware implements AuditorAware<String> {

    /**
     * Returns the current auditor of the application.
     *
     * @return the current auditor.
     */
    @Override
    public Optional<String> getCurrentAuditor() {

        ComplisutraUserDetails userDetails = ComplisutraUtil.currentLoginUser.get();
        return Optional.of(userDetails != null ? userDetails.getUsername() : "SYSTEM");
    }
	
}
