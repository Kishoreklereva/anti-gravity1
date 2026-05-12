package com.complisutra.incident.app.service;

import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.incident.app.domain.entity.Incident;
import com.complisutra.incident.app.domain.repository.IncidentRepository;
import com.complisutra.incident.app.service.model.IncidentDto;
import com.complisutra.incident.app.service.model.IncidentResponseDto;
import com.complisutra.incident.app.service.model.IncidentStatusResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.complisutra.common.constants.TokenConstant.INCIDENT;

@Service
public class IncidentService extends AbstractApplicationService implements IIncidentService {

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private TokenService tokenService;

    // ================= UTIL =================

    private String join(List<String> list) {
        return (list == null || list.isEmpty())
                ? null
                : String.join("||", list);
    }

    private List<String> split(String value) {
        return (value == null || value.isEmpty())
                ? List.of()
                : List.of(value.split("\\|\\|"));
    }

    // ================= SAVE AS DRAFT =================

    @Override
    public IncidentResponseDto saveAsDraft(IncidentDto dto) {

        Incident incident = new Incident();

        ClazzAssembler.dtoToEntityMapping(dto, incident);

        incident.setEvidenceUpload(join(dto.getEvidenceUpload()));
        incident.setRemediationSuggestion(join(dto.getRemediationSuggestion()));
        incident.setInvestigationChecklist(join(dto.getInvestigationChecklist()));

        incident.setStatus("DRAFT");
        incident.setCurrentRole("CREATOR");
        incident.setPendingWithRole("CREATOR");
        incident.setWorkflowStage("DRAFT");

        incident.setIncidentSerialNo(
                tokenService.generateToken(INCIDENT, dto.getOrganisationID()).getToken()
        );

        incident.setActive(true);

        String user =
                SecurityContextHolder.getContext().getAuthentication().getName();

        incident.setCreatedAt(LocalDateTime.now());
        incident.setCreatedBy(user);
        incident.setUpdatedAt(LocalDateTime.now());
        incident.setUpdatedBy(user);

        incidentRepository.save(incident);

        return convertToResponse(incident);
    }

    // ================= CREATE INCIDENT =================

    @Override
    public IncidentResponseDto createIncident(IncidentDto dto) {

        Incident incident = new Incident();

        ClazzAssembler.dtoToEntityMapping(dto, incident);

        incident.setEvidenceUpload(join(dto.getEvidenceUpload()));
        incident.setRemediationSuggestion(join(dto.getRemediationSuggestion()));
        incident.setInvestigationChecklist(join(dto.getInvestigationChecklist()));

        incident.setStatus("CREATED");
        incident.setCurrentRole("CREATOR");
        incident.setPendingWithRole("VALIDATOR");
        incident.setWorkflowStage("CREATED");

        incident.setIncidentSerialNo(
                tokenService.generateToken(INCIDENT, dto.getOrganisationID()).getToken()
        );

        incident.setActive(true);

        String user =
                SecurityContextHolder.getContext().getAuthentication().getName();

        incident.setCreatedAt(LocalDateTime.now());
        incident.setCreatedBy(user);
        incident.setUpdatedAt(LocalDateTime.now());
        incident.setUpdatedBy(user);

        incidentRepository.save(incident);

        return convertToResponse(incident);
    }

    // ================= UPDATE INCIDENT =================

    @Override
    public IncidentResponseDto updateIncident(IncidentDto dto) {

        Incident incident = incidentRepository.findById(dto.getIncidentID())
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        // ================= SAFE FIELD UPDATES =================

        if (dto.getOrganisationID() != null)
            incident.setOrganisationID(dto.getOrganisationID());

        if (dto.getDepartmentID() != null)
            incident.setDepartmentID(dto.getDepartmentID());

        if (dto.getBranchID() != null)
            incident.setBranchID(dto.getBranchID());

        if (dto.getProcessID() != null)
            incident.setProcessID(dto.getProcessID());

        if (dto.getSubProcessID() != null)
            incident.setSubProcessID(dto.getSubProcessID());

        if (dto.getCategory() != null)
            incident.setCategory(dto.getCategory());

        if (dto.getSubCategory() != null)
            incident.setSubCategory(dto.getSubCategory());

        // ================= LIST FIELDS =================

        incident.setEvidenceUpload(join(dto.getEvidenceUpload()));
        incident.setRemediationSuggestion(join(dto.getRemediationSuggestion()));
        incident.setInvestigationChecklist(join(dto.getInvestigationChecklist()));

        // =========================================================
        // 🔥 REVALIDATION FIX
        // =========================================================

        if ("REVALIDATION".equalsIgnoreCase(incident.getStatus())) {

            incident.setStatus("CREATED");
            incident.setCurrentRole("CREATOR");
            incident.setPendingWithRole("VALIDATOR");
            incident.setWorkflowStage("CREATED");
        }

        // ================= AUDIT =================

        incident.setUpdatedAt(LocalDateTime.now());

        incident.setUpdatedBy(
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName()
        );

        incidentRepository.save(incident);

        return convertToResponse(incident);
    }

    // ================= UPDATE DRAFT =================

    @Override
    public IncidentResponseDto updateDraft(IncidentDto dto) {

        Incident incident = incidentRepository.findById(dto.getIncidentID())
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        if (!"DRAFT".equalsIgnoreCase(incident.getStatus())) {
            throw new RuntimeException("Only DRAFT incidents can be updated");
        }

        if (dto.getOrganisationID() != null)
            incident.setOrganisationID(dto.getOrganisationID());

        if (dto.getDepartmentID() != null)
            incident.setDepartmentID(dto.getDepartmentID());

        if (dto.getBranchID() != null)
            incident.setBranchID(dto.getBranchID());

        if (dto.getProcessID() != null)
            incident.setProcessID(dto.getProcessID());

        if (dto.getSubProcessID() != null)
            incident.setSubProcessID(dto.getSubProcessID());

        if (dto.getCategory() != null)
            incident.setCategory(dto.getCategory());

        if (dto.getSubCategory() != null)
            incident.setSubCategory(dto.getSubCategory());

        incident.setEvidenceUpload(join(dto.getEvidenceUpload()));
        incident.setRemediationSuggestion(join(dto.getRemediationSuggestion()));
        incident.setInvestigationChecklist(join(dto.getInvestigationChecklist()));

        incident.setStatus("DRAFT");
        incident.setCurrentRole("CREATOR");
        incident.setPendingWithRole("CREATOR");
        incident.setWorkflowStage("DRAFT");

        incident.setUpdatedAt(LocalDateTime.now());

        incident.setUpdatedBy(
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName()
        );

        incidentRepository.save(incident);

        return convertToResponse(incident);
    }

    // ================= SUBMIT DRAFT =================

    @Override
    public IncidentResponseDto submitDraft(Integer incidentID) {

        Incident incident = incidentRepository.findById(incidentID)
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        incident.setStatus("CREATED");
        incident.setCurrentRole("CREATOR");
        incident.setPendingWithRole("VALIDATOR");
        incident.setWorkflowStage("CREATED");

        return saveAndReturn(incident);
    }

    // ================= VALIDATOR APPROVE =================

    @Override
    public IncidentResponseDto approveByValidator(Integer incidentID) {

        Incident incident = incidentRepository.findById(incidentID)
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        incident.setStatus("VALIDATED");
        incident.setCurrentRole("APPROVER");
        incident.setPendingWithRole("APPROVER");
        incident.setWorkflowStage("VALIDATED");

        return saveAndReturn(incident);
    }

    // ================= VALIDATOR REJECT =================

    @Override
    public IncidentResponseDto rejectByValidator(Integer incidentID) {

        Incident incident = incidentRepository.findById(incidentID)
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        incident.setStatus("REVALIDATION");
        incident.setCurrentRole("CREATOR");
        incident.setPendingWithRole("CREATOR");
        incident.setWorkflowStage("CREATOR_REVALIDATION");

        return saveAndReturn(incident);
    }

    // ================= APPROVER APPROVE =================

    @Override
    public IncidentResponseDto approveIncident(Integer incidentID) {

        Incident incident = incidentRepository.findById(incidentID)
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        incident.setStatus("APPROVED");
        incident.setCurrentRole("APPROVED");
        incident.setPendingWithRole(null);
        incident.setWorkflowStage("APPROVED");

        return saveAndReturn(incident);
    }

    // ================= APPROVER REJECT =================

    @Override
    public IncidentResponseDto rejectByApprover(Integer incidentID) {

        Incident incident = incidentRepository.findById(incidentID)
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        incident.setStatus("REVALIDATION");
        incident.setCurrentRole("VALIDATOR");
        incident.setPendingWithRole("VALIDATOR");
        incident.setWorkflowStage("VALIDATOR_REVALIDATION");

        return saveAndReturn(incident);
    }

    // ================= FIND BY ID =================

    @Override
    public IncidentResponseDto findIncidentById(Integer incidentID) {

        Incident incident = incidentRepository.findById(incidentID)
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        return convertToResponse(incident);
    }

    // ================= INACTIVE =================

    @Override
    public boolean inActiveIncident(Integer incidentID) {

        Incident incident = incidentRepository.findById(incidentID)
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        incident.setActive(false);

        incidentRepository.save(incident);

        return true;
    }

    // ================= FETCH ALL =================

    @Override
    public IncidentStatusResponse findAllIncident(Integer pageNo,
                                                  Integer pageSize,
                                                  String[] status,
                                                  String incidentSerialNo,
                                                  Integer organisationID,
                                                  Integer departmentID,
                                                  Integer branchID) {

        Pageable pageable =
                (pageSize != null && pageSize > 0)
                        ? PageRequest.of(pageNo, pageSize)
                        : Pageable.unpaged();

        List<Incident> incidents =
                incidentRepository
                        .findByStatusInAndIsActiveTrue(List.of(status), pageable)
                        .getContent();

        List<IncidentResponseDto> draft = new ArrayList<>();
        List<IncidentResponseDto> created = new ArrayList<>();
        List<IncidentResponseDto> validated = new ArrayList<>();
        List<IncidentResponseDto> approved = new ArrayList<>();
        List<IncidentResponseDto> revalidated = new ArrayList<>();

        for (Incident incident : incidents) {

            IncidentResponseDto dto = convertToResponse(incident);

            switch (incident.getStatus()) {

                case "DRAFT" -> draft.add(dto);

                case "CREATED" -> created.add(dto);

                case "VALIDATED" -> validated.add(dto);

                case "APPROVED" -> approved.add(dto);

                case "REVALIDATION" -> revalidated.add(dto);
            }
        }

        IncidentStatusResponse response = new IncidentStatusResponse();

        response.setDraftIncident(toPage(draft, pageable));
        response.setCreatedIncident(toPage(created, pageable));
        response.setValidatedIncident(toPage(validated, pageable));
        response.setApprovedIncident(toPage(approved, pageable));
        response.setRevalidatedIncident(toPage(revalidated, pageable));

        return response;
    }

    // ================= COMMON =================

    private IncidentResponseDto convertToResponse(Incident incident) {

        IncidentResponseDto response = new IncidentResponseDto();

        ClazzAssembler.persistenceObjToDto(incident, response);

        response.setEvidenceUpload(split(incident.getEvidenceUpload()));
        response.setRemediationSuggestion(split(incident.getRemediationSuggestion()));
        response.setInvestigationChecklist(split(incident.getInvestigationChecklist()));

        return response;
    }

    private IncidentResponseDto saveAndReturn(Incident incident) {

        incident.setUpdatedAt(LocalDateTime.now());

        incident.setUpdatedBy(
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName()
        );

        incidentRepository.save(incident);

        return convertToResponse(incident);
    }

    private PaginationResponse<List<IncidentResponseDto>> toPage(
            List<IncidentResponseDto> list,
            Pageable pageable
    ) {

        PaginationResponse<List<IncidentResponseDto>> res =
                new PaginationResponse<>();

        res.setData(list);

        res.setPageNo(
                pageable.isPaged()
                        ? pageable.getPageNumber()
                        : 0
        );

        res.setPageSize(
                pageable.isPaged()
                        ? pageable.getPageSize()
                        : list.size()
        );

        res.setTotalRecords((long) list.size());

        res.setTotalPages(1);

        return res;
    }
}