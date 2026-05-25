package com.complisutra.aiprocess.repository;

import com.complisutra.aiprocess.entity.AiProcessSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AiProcessSubmissionRepository extends JpaRepository<AiProcessSubmission, Long> {

    List<AiProcessSubmission> findByStatus(String status);

    // 🔗 REQUIRED FOR RCSA LINKING
    Optional<AiProcessSubmission> findByProcessIdAndDepartmentIdAndProductId(
            String processId,
            String departmentId,
            String productId);
}