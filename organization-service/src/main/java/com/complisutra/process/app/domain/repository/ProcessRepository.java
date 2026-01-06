package com.complisutra.process.app.domain.repository;

import com.complisutra.organisation.app.domain.entity.Organisation;
import com.complisutra.process.app.domain.entity.Process;
import com.complisutra.user.app.domain.entity.Roles;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProcessRepository extends JpaRepository<Process, Integer> {

    Optional<Process> findByProcessNameAndIsActiveAndOrganisationID(String processName,boolean isActive, int organisationID);

    List<Process> findByStatus(String status);

    Optional<Process> findByProcessSerialNo(String processSerialNo);


    @Query(value = "SELECT * FROM process " +
            "WHERE is_active = :isActive AND parent_process_id = 0",
            nativeQuery = true)
    List<Process> findByParentProcessIDAndIsActive(@Param("isActive") boolean isActive);


    @Query(value = "SELECT * FROM process " +
            "WHERE is_active = :isActive " +
            "AND status IN('DRAFT','SUBMITTED') " +
            "AND (:processName IS NULL OR process_name = :processName) " ,
            nativeQuery = true)
    Optional<List<Process>> findByIsActiveAndProcessName(boolean isActive, String processName);


    @Query(value = "select p.process_id, p.process_serial_no, p.parent_process_id,p.process_name,p.department_id, p.is_active,p.level1_basel_business_line,p.level2_basel_business_line," +//7
            " p.process_owner, p.status, p.delta_notes, p.approver_notes,p.created_time,p.created_by,p.last_modified_by,p.last_modified_date,GROUP_CONCAT(pm.product_name) ,org.organisation_name as organisationName,c.circular_name as circularName,p.organisation_id,dept.organisation_name as department_name " +//19
            " FROM  process p "+
            "  join  organisation dept on dept.organisation_id = p.department_id and dept.organisation_type = 'Department' " +
            "  join organisation org on org.organisation_id = p.organisation_id and org.organisation_type = 'Organisation'" +
            " LEFT JOIN  process_product_mapping ppm ON p.process_id = ppm.process_id " +
            " LEFT JOIN  product_master pm ON ppm.product_id = pm.product_id " +
            " LEFT JOIN  circular c ON p.circular_id = c.circular_id " +
            " WHERE p.is_active = true" +
            " AND (:processName IS NULL OR p.process_name like :processName%)"+
            " AND (:status IS NULL OR p.status in (:status))"+
            " AND (:processSerialNo IS NULL OR p.process_serial_no like :processSerialNo%)"+
            " AND (:productName IS NULL OR product_name like :productName%)"+
            " AND (:organisationID IS NULL OR p.organisation_id = :organisationID)"+
            " AND (:organisationName IS NULL OR dept.organisation_name like :organisationName%) GROUP BY p.process_id ORDER BY CAST(SUBSTRING(p.process_serial_no, 3) AS UNSIGNED) DESC",
            nativeQuery = true)
    Page<Object[]> findByProcessNameAndStatusAndProductName(String[] status, String processSerialNo, String processName, String productName, String organisationName,Integer organisationID, Pageable pageable);

    @Query(value = "select status ,count(*) from process GROUP BY status",nativeQuery = true)
    List<Object[]>  getProcessStatusCount();


    @Query(value = "SELECT p.process_id,p.process_name,sp.sub_process_id,sp.sub_process_name from process p join sub_process sp on p.process_id=sp.process_id "+
            "WHERE p.process_id =:processID", nativeQuery = true)
    List<Object[]> getProcess(Integer  processID);

    @Query(
      value =
          "SELECT "
              + " p.process_id , p.process_serial_no , p.parent_process_id , p.process_name  , p.department_id , " //5
              + " p.circular_id , p.status , p.process_owner  , p.delta_notes , p.approver_notes , " //10
              + " p.level1_basel_business_line, p.level2_basel_business_line  , p.created_by ,  p.created_time , p.last_modified_by , p.last_modified_date , " //16
              + " sp.sub_process_id , sp.sub_process_name  , sp.sub_process_owner , org.organisation_name as organisation_name, dept.organisation_name as department_name, " //21
              + " group_concat(pm.product_name), c.circular_name,group_concat(pm.product_id),p.organisation_id " //24
              + " from process p "
              + " left join organisation dept on dept.organisation_id = p.department_id and dept.organisation_type = 'Department' "
              + " left join organisation org on org.organisation_id = p.organisation_id and org.organisation_type = 'Organisation' "
              + " left join sub_process sp on sp.process_id = p.process_id and sp.is_active = true "
              + " left join process_product_mapping ppm on ppm.process_id = p.process_id "
              + " left join product_master pm on pm.product_id = ppm.product_id "
              + " left join circular c on c.circular_id = p.circular_id and c.is_active = true "
              + " where p.process_id = :processID and p.is_active = true group by p.process_id, sp.sub_process_id ",
      nativeQuery = true)
    List<Object[]> getProcessSummary(Integer processID);

    @Query(value = "SELECT " +
            " r.risk_id, rm.process_id , rm.sub_process_id , r.level1_basel_business_line , r.level2_basel_business_line ,  " + //5
            " r.level1_event_category , r.level2_event_category , r.risk_description , r.risk_category , r.risk_owner ,  " + // 10
            " r.frequency , r.risk_number , r.internal_activity_mapping , r.risk_probability , r.risk_severity ,  " + //15
            "  , rm.circular_id ,  " + //20
            " rm.regulation_id ,   cm.control_id , cm.control_description , cm.control_owner ,  " + //23
            " cm.control_frequency , cm.level_of_review , cm.level_of_automation , cm.level_of_detection , cm.coso_component ,  " + //28
            " cm.control_number   " + //31
            " FROM risk_mapping rm " +
            " JOIN risk r ON rm.risk_id = r.risk_id"+
            " LEFT JOIN risk_control_mapping rcm on rcm.risk_mapping_id = rm.risk_mapping_id  " +
            " LEFT JOIN control_master cm on cm.control_id = rcm.control_id and cm.is_active = true  " +
            " WHERE rm.process_id = :processID and rm.is_active = true", nativeQuery = true)
    List<Object[]> getRiskControlDetails(Integer processID);


    @Query(value = "SELECT " +
            "cm.control_id , cm.control_description , cm.control_owner , cm.control_frequency , cm.level_of_review , cm.level_of_automation , " + //5
            " cm.level_of_detection , cm.coso_component , cm.control_number ,r.risk_description  " + //9
            " FROM risk_mapping rm " +
            " JOIN risk r ON rm.risk_id = r.risk_id"+
            " LEFT JOIN risk_control_mapping rcm on rcm.risk_mapping_id = rm.risk_mapping_id  " +
            " LEFT JOIN control_master cm on cm.control_id = rcm.control_id and cm.is_active = true  " +
            " WHERE rm.risk_mapping_id = :riskMappingID and rm.is_active = true and rcm.is_active=true", nativeQuery = true)
    List<Object[]> getControlDetails(Integer riskMappingID);


    @Query(value = "SELECT " +
            " r.risk_id, rm.process_id , rm.sub_process_id , r.level1_basel_business_line , r.level2_basel_business_line ,  " + //4
            " r.level1_event_category , r.level2_event_category , r.risk_description , r.risk_category , r.risk_owner ,  " + // 9
            " r.frequency , r.risk_number , r.risk_probability , r.risk_severity ,  " + //13
            "    rm.circular_id ,  " + //14
            " rm.regulation_id,rm.risk_mapping_id "+ //17
            " FROM risk_mapping rm " +
            " JOIN risk r ON rm.risk_id = r.risk_id"+
            " LEFT JOIN risk_control_mapping rcm on rcm.risk_mapping_id = rm.risk_mapping_id  " +
            " WHERE rm.process_id = :processID  AND (:subProcessID IS NULL OR rm.sub_process_id =:subProcessID) and rm.is_active = true", nativeQuery = true)
    List<Object[]> getRiskDetails(Integer processID,Integer subProcessID);

    @Query(value = "select status, count(*) from process where is_active = 1 and organisation_id = :organisationID group by status", nativeQuery = true)
    List<Object[]> getProcessStatusWiseCount(Integer organisationID);




}
