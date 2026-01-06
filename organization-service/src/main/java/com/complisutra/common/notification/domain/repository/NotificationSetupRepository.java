package com.complisutra.common.notification.domain.repository;

import com.complisutra.common.notification.domain.entity.NotificationSetup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationSetupRepository extends JpaRepository<NotificationSetup, Integer> {
}
