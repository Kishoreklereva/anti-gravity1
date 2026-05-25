package com.complisutra.rcsa.service;

import com.complisutra.aiprocess.entity.AiProcessSubmission;
import com.complisutra.aiprocess.repository.AiProcessSubmissionRepository;
import com.complisutra.rcsa.dto.RcsaApproveRequest;
import com.complisutra.rcsa.entity.RcsaResult;
import com.complisutra.rcsa.repository.RcsaResultRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class RcsaService {

    private final RcsaResultRepository rcsaResultRepository;
    private final AiProcessSubmissionRepository aiProcessSubmissionRepository;

    public RcsaService(
            RcsaResultRepository rcsaResultRepository,
            AiProcessSubmissionRepository aiProcessSubmissionRepository) {
        this.rcsaResultRepository = rcsaResultRepository;
        this.aiProcessSubmissionRepository = aiProcessSubmissionRepository;
    }

    public RcsaResult approve(RcsaApproveRequest request) {

        // STEP 1: FIND AI PROCESS RECORD
        AiProcessSubmission aiProcess = aiProcessSubmissionRepository
                .findByProcessIdAndDepartmentIdAndProductId(
                        request.getProcessId(),
                        request.getDepartmentId(),
                        request.getProductId())
                .orElseThrow(() -> new RuntimeException(
                        "AI Process Submission not found"));

        // STEP 2: CREATE RCSA RESULT
        RcsaResult result = new RcsaResult();

        // TRACEABILITY LINK
        result.setAiProcessSubmissionId(aiProcess.getId());

        // BUSINESS IDENTIFIERS
        result.setProcessId(request.getProcessId());
        result.setDepartmentId(request.getDepartmentId());
        result.setProductId(request.getProductId());

        // AI OUTPUTS
        result.setResidualRisk(request.getResidualRisk());
        result.setResidualRiskInterpretation(
                request.getResidualRiskInterpretation());
        result.setInterpretation(request.getInterpretation());

        // APPROVAL INFO
        result.setApprovedBy(request.getApprovedBy());
        result.setStatus("APPROVED");

        // AUDIT
        result.setCreatedAt(LocalDateTime.now());
        result.setCreatedTime(LocalDateTime.now());
        result.setCreatedBy(request.getApprovedBy());

        result.setIsActive(true);

        // STEP 3: SAVE
        return rcsaResultRepository.save(result);
    }
}
