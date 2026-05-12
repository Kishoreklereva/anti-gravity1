package com.complisutra.aiprocess.service;

import com.complisutra.aiprocess.dto.*;
import com.complisutra.aiprocess.entity.AiProcessSubmission;
import com.complisutra.aiprocess.repository.AiProcessSubmissionRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiProcessService {

    private final AiProcessSubmissionRepository repository;

    public AiProcessService(AiProcessSubmissionRepository repository) {
        this.repository = repository;
    }

    // CREATE (DRAFT)
    public AiProcessResponse create(AiProcessRequest request) {

        AiProcessSubmission entity = new AiProcessSubmission();

        entity.setProcessId(request.getProcessId());
        entity.setSubProcessId(request.getSubProcessId());

        entity.setStatus("DRAFT");

        // Store real AI payload
        entity.setAiPayloadJson(request.getAiPayloadJson());

        AiProcessSubmission saved = repository.save(entity);

        return buildResponse(saved);
    }

    // SUBMIT → VALIDATED
    public AiProcessResponse submit(Long id) {

        AiProcessSubmission entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "AI submission not found with id: " + id));

        entity.setStatus("VALIDATED");

        AiProcessSubmission saved = repository.save(entity);

        return buildResponse(saved);
    }

    // REJECT → REJECTED
    public AiProcessResponse reject(Long id) {

        AiProcessSubmission entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "AI submission not found with id: " + id));

        entity.setStatus("REJECTED");

        AiProcessSubmission saved = repository.save(entity);

        return buildResponse(saved);
    }

    // GET BY STATUS
    public List<AiProcessResponse> getByStatus(String status) {

        List<AiProcessSubmission> submissions = repository.findByStatus(status);

        return submissions.stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
    }

    // COMMON RESPONSE BUILDER
    private AiProcessResponse buildResponse(AiProcessSubmission saved) {

        AiProcessResponse response = new AiProcessResponse();

        response.setId(saved.getId());
        response.setStatus(saved.getStatus());
        response.setProcessId(saved.getProcessId());
        response.setSubProcessId(saved.getSubProcessId());

        return response;
    }
}
