package com.complisutra.common.notification.domain.repository;


import java.util.List;

import com.complisutra.common.notification.domain.entity.EventMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventMasterRepository extends JpaRepository<EventMaster, Integer> {
    public List<EventMaster> findByEventName(String eventName);
}
