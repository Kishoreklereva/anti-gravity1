package com.complisutra.breachreporting.app.domain.repository;

import com.complisutra.breachreporting.app.domain.entity.Breach;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BreachRepository extends JpaRepository<Breach,Integer> {

    @Query(value = "select b.breach_id,b.breach_owner,b.internal_business_line,b.date_of_breach, "+ //4
   " b.reported_date,b.source_of_breach, b.level1_risk_category,b.level2_risk_category, b.brief_description,b.creator_comment," + //9
   " b.acceptor_comment,b.remediater_comment,b.approver_comment,b.rejector_comment," + //14
   " b.status,b.breach_serial_number,b.breach_attachment_path,b.organisation_id,"+ //18
   " org.organisation_name AS organisation_name,dept.organisation_name AS department_name, branch.organisation_name AS branch_name,b.organisation_type,"+//24
   " b.created_time,b.created_by,b.last_modified_by,b.last_modified_date, branch.parent_id,dept.parent_id "+//26
    "  FROM breach b " +
    "  LEFT JOIN organisation branch ON branch.organisation_id = b.organisation_id AND branch.organisation_type = 'Branch'" +
    "  LEFT JOIN organisation dept ON dept.organisation_id = COALESCE(branch.parent_id, b.organisation_id) AND dept.organisation_type = 'Department'" +
    "  LEFT JOIN organisation org ON org.organisation_id = COALESCE(dept.parent_id, b.organisation_id) AND org.organisation_type = 'Organisation'" +
     " WHERE b.is_active = true"+
   " AND (:breachNumber IS NULL OR b.breach_serial_number like :breachNumber%)"+
//   " AND (:issueTitle IS NULL OR i.issue_title like :issueTitle%)"+
   " AND (:status IS NULL OR b.status in (:status)) "+
   "AND ((:orgType IS NULL AND :organisationID IS NULL) OR " +
   "     (:orgType = 'Organisation' AND org.organisation_id = :organisationID) OR " +
   "     (:orgType = 'Department' AND dept.organisation_id = :organisationID) OR " +
   "     (:orgType = 'Branch' AND branch.organisation_id = :organisationID)) ORDER BY CAST(SUBSTRING(b.breach_serial_number, 4) AS UNSIGNED) DESC",
   nativeQuery = true)
    Page<Object[]> findAllIssue(String[] status,Integer organisationID,String breachNumber, String orgType,Pageable pageable);

    @Query(value ="select b.breach_id,b.breach_owner,b.internal_business_line,b.date_of_breach, " +
   " b.reported_date,b.source_of_breach, b.level1_risk_category,b.level2_risk_category,b.brief_description, "+
   " b.detailed_description,b.regulation_policy , b.category,b.severity, "+
   " b.actual_loss,b.estimated_loss,b.non_functional_impact,b.root_cause,b.contributing_factor,b.creator_comment," +
   " b.acceptor_comment,b.remediater_comment,b.approver_comment,b.rejector_comment,b.breach_attachment_path,b.status,b.breach_serial_number, "+
   " b.organisation_id, r.risk_id,r.risk_description,rm.risk_mapping_id ,rm.sub_process_id,rm.regulation_id, sp.sub_process_name,rg.regulation_description,  " +
   "  org.organisation_name AS organisation_name,dept.organisation_name AS department_name, branch.organisation_name AS branch_name,b.organisation_type,r.risk_category ,branch.parent_id,dept.parent_id " +
   "  FROM breach b " +
   "  JOIN risk r ON r.risk_id =b.risk_id" +
   "  LEFT JOIN risk_mapping rm on b.risk_mapping_id = rm.risk_mapping_id" +
   "  LEFT JOIN organisation branch ON branch.organisation_id = b.organisation_id AND branch.organisation_type = 'Branch'" +
   "  LEFT JOIN organisation dept ON dept.organisation_id = COALESCE(branch.parent_id, b.organisation_id) AND dept.organisation_type = 'Department'" +
   "  LEFT JOIN organisation org ON org.organisation_id = COALESCE(dept.parent_id, b.organisation_id) AND org.organisation_type = 'Organisation'" +
   "  LEFT JOIN sub_process sp on rm.sub_process_id = sp.sub_process_id" +
   "  LEFT   JOIN regulation rg ON rm.regulation_id = rg.regulation_id" +
   "  WHERE b.is_active = true AND b.breach_id = :breachID",nativeQuery = true)
    List<Object[]> findByBreachID(@Param("breachID") int breachID);

    @Query(value = "select status, count(*) from breach where is_active = 1 and organisation_id in (:organisationIDs) group by status", nativeQuery = true)
    List<Object[]> getIssueStatusWiseCount(List<Integer> organisationIDs);

    List<Breach> findByStatusAndIsActive(String status, boolean isActive);


}
