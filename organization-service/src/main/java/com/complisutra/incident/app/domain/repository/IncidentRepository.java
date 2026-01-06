package com.complisutra.incident.app.domain.repository;

import com.complisutra.incident.app.domain.entity.Incident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident,Integer> {

    @Query(value = "select i.incident_id,i.organisation_id,i.department_id,i.branch_id, i.risk_id,"+ //4
            " i.process_id,i.sub_process_id,org.organisation_name AS organisation_name,dept.organisation_name AS department_name,"+ //8
            " branch.organisation_name AS branch_name,p.process_name,sp.sub_process_name,i.category,i.sub_category,"+ //13
            " i.creator_notes,i.validator_notes,i.approver_notes,i.status,i.incident_serial_no," + //18
            " i.description_of_the_incident,i.date_of_detection_of_the_incident,i.insurance_other_recoveries,i.action_taken,i.long_term_action,"+ //23
            " i.created_time,i.created_by,i.last_modified_by,i.last_modified_date"+ //27
            " FROM incident i "+
            " LEFT JOIN organisation branch ON branch.organisation_id = i.branch_id "+
            " LEFT JOIN organisation dept ON dept.organisation_id = i.department_id "+
            " LEFT JOIN organisation org ON org.organisation_id =  i.branch_id "+
            " LEFT JOIN process p ON i.process_id = p.process_id"+
            " LEFT JOIN sub_process sp on i.sub_process_id = sp.sub_process_id " +
            " WHERE i.is_active = true"+
            " AND (:incidentSerialNo IS NULL OR i.incident_serial_no like :incidentSerialNo%)"+
            " AND (:organisationID IS NULL OR i.organisation_id = :organisationID)"+
            " AND (:departmentID IS NULL OR i.department_id = :departmentID)"+
            " AND (:branchID IS NULL OR i.branch_id = :branchID)"+
            " AND (:status IS NULL OR i.status in (:status))  ORDER BY CAST(SUBSTRING(i.incident_serial_no, 3) AS UNSIGNED) DESC " ,nativeQuery = true)
    Page<Object[]> findByIncidentStatus(String[] status,String incidentSerialNo,Integer organisationID,Integer departmentID,Integer branchID, Pageable pageable);

    @Query(value = "select i.incident_id,i.organisation_id,i.department_id,i.branch_id, i.risk_id,"+ //4
            " i.process_id,i.sub_process_id,org.organisation_name AS organisation_name,dept.organisation_name AS department_name,"+ //8
            " branch.organisation_name AS branch_name,p.process_name,sp.sub_process_name,i.category,i.sub_category,"+ //13
            " i.creator_notes,i.validator_notes,i.approver_notes,i.status,i.incident_serial_no," + //18
            " i.description_of_the_incident,i.date_of_detection_of_the_incident,i.insurance_other_recoveries,i.action_taken,i.long_term_action,"+ //23
            " i.level1_basel_business_line,i.level2_basel_business_line,i.level1_event_category, i.level2_event_category,i.date_of_reporting, i.root_cause_of_the_event," + //29
            " i.actual_loss ,i.near_miss_event,i.estimated_loss_amount, "+ //32
            " i.net_actual_loss,i.net_actual_loss_with_insurance,"+ //34
            " i.insurance_other_recoveries ,i.identifier ,i.approver,  i.contributing_factor_reason,"+//38
            " i.created_time,i.created_by,i.last_modified_by,i.last_modified_date"+//38
            " FROM incident i "+
//            " LEFT JOIN risk_mapping rm on i.risk_mapping_id = rm.risk_mapping_id"+
            " LEFT JOIN risk r ON r.risk_id = i.risk_id"+
            " LEFT JOIN organisation branch ON branch.organisation_id = i.branch_id "+
            " LEFT JOIN organisation dept ON dept.organisation_id = i.department_id "+
            " LEFT JOIN organisation org ON org.organisation_id =  i.organisation_id "+
            " LEFT JOIN process p ON i.process_id = p.process_id"+
            " LEFT JOIN sub_process sp on i.sub_process_id = sp.sub_process_id " +
            " WHERE i.is_active = true AND  i.incident_id=:incidentID " ,nativeQuery = true)
    List<Object[]> findByIncidentId(Integer incidentID);

    List<Incident> findByStatusAndIsActive(String status, boolean isActive);


    @Query(value = "select status, count(*) from incident where is_active = 1 and organisation_id = :organisationID group by status", nativeQuery = true)
    List<Object[]> getIncidentStatusWiseCount(Integer organisationID);

}
