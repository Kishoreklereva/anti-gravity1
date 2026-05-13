package com.complisutra.aiprocess.service;

import com.complisutra.aiprocess.dto.AiProcessRequest;
import com.complisutra.aiprocess.dto.AiProcessResponse;
import com.complisutra.aiprocess.entity.AiProcessSubmission;
import com.complisutra.aiprocess.repository.AiProcessSubmissionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiProcessService {

    private final AiProcessSubmissionRepository repository;
    private final ObjectMapper objectMapper;

    public AiProcessService(
            AiProcessSubmissionRepository repository,
            ObjectMapper objectMapper) {

        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    // CREATE (DRAFT)
    public AiProcessResponse create(AiProcessRequest request) {

        try {

            AiProcessSubmission entity = new AiProcessSubmission();

            entity.setStatus("DRAFT");

            // Store full request as JSON
            String payload = objectMapper.writeValueAsString(request);
            entity.setAiPayloadJson(payload);

            // Convert request to JSON tree
            JsonNode root = objectMapper.valueToTree(request);
            JsonNode dataNode = root.path("data");

            // -----------------------------
            // 1. PROCESS ID (common)
            // -----------------------------
            String processId = dataNode.path("process_id").asText(null);

            // -----------------------------
            // 2. SUB PROCESS ID (fallback logic)
            // -----------------------------
            String subProcessId = dataNode.path("sub_process_id").asText(null);

            // If simple format not present → check AI nested format
            if (subProcessId == null) {

                JsonNode extractedDetails = dataNode.path("extracted_details");
                JsonNode subProcesses = extractedDetails.path("sub_processes");

                if (subProcesses.isArray() && subProcesses.size() > 0) {

                    subProcessId = subProcesses
                            .get(0)
                            .path("sub_process_id")
                            .asText(null);
                }
            }

            // Set values
            entity.setProcessId(processId);
            entity.setSubProcessId(subProcessId);

            AiProcessSubmission saved = repository.save(entity);

            return buildResponse(saved);

        } catch (Exception e) {

            throw new RuntimeException("Failed to store AI payload", e);
        }
    }

    // SUBMIT → VALIDATED
    public AiProcessResponse submit(Long id) {

        AiProcessSubmission entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "AI submission not found with id: " + id));

        entity.setStatus("VALIDATED");

        return buildResponse(repository.save(entity));
    }

    // REJECT → REJECTED
    public AiProcessResponse reject(Long id) {

        AiProcessSubmission entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "AI submission not found with id: " + id));

        entity.setStatus("REJECTED");

        return buildResponse(repository.save(entity));
    }

    // GET BY STATUS
    public List<AiProcessResponse> getByStatus(String status) {

        return repository.findByStatus(status)
                .stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
    }

    // RESPONSE BUILDER
    private AiProcessResponse buildResponse(AiProcessSubmission saved) {

        AiProcessResponse response = new AiProcessResponse();

        response.setId(saved.getId());
        response.setStatus(saved.getStatus());
        response.setProcessId(saved.getProcessId());
        response.setSubProcessId(saved.getSubProcessId());

        return response;
    }
}