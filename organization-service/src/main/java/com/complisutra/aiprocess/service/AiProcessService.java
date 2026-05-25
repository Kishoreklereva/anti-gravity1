package com.complisutra.aiprocess.service;

import com.complisutra.aiprocess.dto.AiProcessRequest;
import com.complisutra.aiprocess.dto.AiProcessResponse;
import com.complisutra.aiprocess.entity.AiProcessSubmission;
import com.complisutra.aiprocess.repository.AiProcessSubmissionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

            // Store full payload
            String payload = objectMapper.writeValueAsString(request);
            entity.setAiPayloadJson(payload);

            JsonNode root = objectMapper.valueToTree(request);
            JsonNode dataNode = root.path("data");

            // PROCESS ID
            String processId = dataNode.path("process_id").asText(null);

            // SUB PROCESS ID
            String subProcessId = dataNode.path("sub_process_id").asText(null);

            JsonNode extractedDetails = dataNode.path("extracted_details");

            // fallback sub process
            if (subProcessId == null) {

                JsonNode subProcesses = extractedDetails.path("sub_processes");

                if (subProcesses.isArray() && subProcesses.size() > 0) {

                    subProcessId = subProcesses
                            .get(0)
                            .path("sub_process_id")
                            .asText(null);
                }
            }

            // DEPARTMENT + PRODUCT
            String departmentId = extractedDetails.path("department_id").asText(null);
            String productId = extractedDetails.path("product_id").asText(null);

            // RISK IDS (MULTIPLE)
            List<String> riskIdsList = new ArrayList<>();

            JsonNode risksNode = dataNode.path("risks");

            if (risksNode.isArray()) {

                for (JsonNode risk : risksNode) {

                    String riskId = risk.path("risk_id").asText(null);

                    if (riskId != null) {
                        riskIdsList.add(riskId);
                    }
                }
            }

            String riskIdsJson = objectMapper.writeValueAsString(riskIdsList);

            entity.setProcessId(processId);
            entity.setSubProcessId(subProcessId);
            entity.setDepartmentId(departmentId);
            entity.setProductId(productId);
            entity.setRiskIds(riskIdsJson);

            AiProcessSubmission saved = repository.save(entity);

            return buildResponse(saved);

        } catch (Exception e) {
            throw new RuntimeException("Failed to store AI payload", e);
        }
    }

    // SUBMIT
    public AiProcessResponse submit(Long id) {

        AiProcessSubmission entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));

        entity.setStatus("VALIDATED");

        return buildResponse(repository.save(entity));
    }

    // REJECT
    public AiProcessResponse reject(Long id) {

        AiProcessSubmission entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));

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
        response.setDepartmentId(saved.getDepartmentId());
        response.setProductId(saved.getProductId());

        try {
            List<String> riskIds = objectMapper.readValue(
                    saved.getRiskIds(),
                    new TypeReference<List<String>>() {
                    });

            response.setRiskIds(riskIds);

        } catch (Exception e) {
            response.setRiskIds(new ArrayList<>());
        }

        return response;
    }
}