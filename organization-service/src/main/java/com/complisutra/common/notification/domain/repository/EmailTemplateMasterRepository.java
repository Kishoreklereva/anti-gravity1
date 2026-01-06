package com.complisutra.common.notification.domain.repository;

import com.complisutra.common.notification.domain.entity.EmailTemplateMaster;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailTemplateMasterRepository extends JpaRepository<EmailTemplateMaster, Integer> {
    public List<EmailTemplateMaster> findByEventMasterId(Integer eventMasterId);
}
