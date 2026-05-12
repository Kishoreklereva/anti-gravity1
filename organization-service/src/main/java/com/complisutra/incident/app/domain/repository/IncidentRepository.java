package com.complisutra.incident.app.domain.repository;

import com.complisutra.incident.app.domain.entity.Incident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Integer> {

    // ============================================================
    // EXISTING REPORT QUERY
    // ============================================================

    @Query(value = "select i.incident_id,i.organisation_id,i.department_id,i.branch_id, i.risk_id," +
            " i.process_id,i.sub_process_id,org.organisation_name AS organisation_name,dept.organisation_name AS department_name," +
            " i.status,i.incident_serial_no," +
            " i.description_of_the_incident,i.date_of_detection_of_the_incident," +
            " i.created_time,i.created_by,i.last_modified_by,i.last_modified_date" +
            " FROM incident i " +
            " LEFT JOIN organisation branch ON branch.organisation_id = i.branch_id " +
            " LEFT JOIN organisation dept ON dept.organisation_id = i.department_id " +
            " LEFT JOIN organisation org ON org.organisation_id = i.organisation_id " +
            " WHERE i.is_active = true " +
            " AND (:incidentSerialNo IS NULL OR i.incident_serial_no like CONCAT(:incidentSerialNo,'%')) " +
            " AND (:organisationID IS NULL OR i.organisation_id = :organisationID) " +
            " AND (:departmentID IS NULL OR i.department_id = :departmentID) " +
            " AND (:branchID IS NULL OR i.branch_id = :branchID) " +
            " AND (:status IS NULL OR i.status in (:status)) " +
            " ORDER BY i.incident_id DESC",
            nativeQuery = true)
    Page<Object[]> findByIncidentStatus(String[] status,
                                        String incidentSerialNo,
                                        Integer organisationID,
                                        Integer departmentID,
                                        Integer branchID,
                                        Pageable pageable);

    // ============================================================
    // FIND BY ID
    // ============================================================

    @Query(value = "SELECT * FROM incident WHERE is_active = true AND incident_id = :incidentID",
            nativeQuery = true)
    List<Object[]> findByIncidentId(Integer incidentID);

    // ============================================================
    // STATUS BASED FETCH
    // ============================================================

    Page<Incident> findByStatusInAndIsActiveTrue(List<String> status, Pageable pageable);

    List<Incident> findByStatusInAndIsActiveTrue(List<String> status);

    List<Incident> findByStatusAndIsActive(String status, boolean isActive);

    // ============================================================
    // CREATOR WORKFLOW
    // ============================================================

    // Draft tab
    List<Incident> findByStatusAndCurrentRoleAndIsActiveTrue(
            String status,
            String currentRole
    );

    // Revalidation tab
    List<Incident> findByStatusAndCurrentRoleAndWorkflowStageAndIsActiveTrue(
            String status,
            String currentRole,
            String workflowStage
    );

    // ============================================================
    // VALIDATOR WORKFLOW
    // ============================================================

    // Created tab
    List<Incident> findByStatusAndCurrentRoleAndIsActiveTrueOrderByIncidentIDDesc(
            String status,
            String currentRole
    );

    // Validator Revalidation
    List<Incident> findByStatusAndWorkflowStageAndIsActiveTrue(
            String status,
            String workflowStage
    );

    // ============================================================
    // APPROVER WORKFLOW
    // ============================================================

    // Validated tab
    List<Incident> findByStatusAndCurrentRoleAndWorkflowStageAndIsActiveTrueOrderByIncidentIDDesc(
            String status,
            String currentRole,
            String workflowStage
    );

    // ============================================================
    // APPROVED TAB (VISIBLE EVERYWHERE)
    // ============================================================

    List<Incident> findByStatusAndIsActiveTrueOrderByIncidentIDDesc(
            String status
    );

    // ============================================================
    // DASHBOARD COUNT
    // ============================================================

    @Query(value = "select status, count(*) from incident " +
            "where is_active = 1 and organisation_id = :organisationID group by status",
            nativeQuery = true)
    List<Object[]> getIncidentStatusWiseCount(Integer organisationID);
}