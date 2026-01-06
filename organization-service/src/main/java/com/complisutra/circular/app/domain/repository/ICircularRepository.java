package com.complisutra.circular.app.domain.repository;

import com.complisutra.circular.app.domain.entity.Circular;
import com.complisutra.process.app.domain.entity.Process;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ICircularRepository extends JpaRepository<Circular, Integer> {

    Optional<Circular> findByCircularNameAndIsActiveAndOrganisationID(String circularName, boolean isActive, int organisationID);
    @Query(value = "select c.circular_id,c.circular_no,c.circular_name,c.group_circular_id FROM Circular c"+
            " join group_circular g on g.group_circular_id = c.group_circular_id "+
            " WHERE c.is_active = true AND c.circular_status='APPROVED' "+
            "AND (:departmentID IS NULL OR g.department_id = :departmentID)",nativeQuery = true)
    List<Object[]> findByDepartmentID(Integer departmentID);

    @Query(value = " FROM Circular WHERE isActive = :isActive AND circularStatus='APPROVED' AND groupCircularID= :groupCircularID ")
    List<Circular> findByIsActiveAndGroupCircular(boolean isActive, Integer groupCircularID);


    @Query(value = "select c.circular_id,c.circular_no,c.circular_name,c.group_circular_id,c.external_regulations,c.brief_about_it, "+ //5
            " c.internal_policy,c.issuing_authority,c.circular_status,c.creator_notes,c.validator_notes, c.circular_serial_no,"+ //11
            " g.department_id,org.organisation_name as organisationName,GROUP_CONCAT(pm.product_name),c.organisation_id," +//15
            " c.created_time,c.created_by,c.last_modified_by,c.last_modified_date" +//19
            " FROM  circular c " +
            " join group_circular g on g.group_circular_id = c.group_circular_id "+
            " join organisation dept on dept.organisation_id = g.department_id and dept.organisation_type = 'Department' "+
            " join organisation org on org.organisation_id = c.organisation_id and org.organisation_type = 'Organisation' "+
            " LEFT JOIN  process_product_mapping ppm ON c.circular_id = ppm.circular_id " +
            " LEFT JOIN  product_master pm ON ppm.product_id = pm.product_id" +
            " WHERE c.is_active = true " +
            " AND (:circularName IS NULL OR c.circular_name like :circularName%)"+
            " AND (:status IS NULL OR c.circular_status in (:status))"+
            " AND (:circularSerialNo IS NULL OR c.circular_serial_no like :circularSerialNo%)"+
            " AND (:productName IS NULL OR product_name like :productName%) "+
            " AND (:organisationID IS NULL OR c.organisation_id = :organisationID)"+
            " AND (:organisationName IS NULL OR dept.organisation_name like :organisationName%) GROUP BY c.circular_id  ORDER BY CAST(SUBSTRING( c.circular_serial_no, 4) AS UNSIGNED) DESC",
            nativeQuery = true)
    Page<Object[]> findByCircularNameAndCircularStatus(String[] status, String circularSerialNo, String circularName,String productName,String organisationName, Integer organisationID,Pageable pageable);


    @Query(
            value =
                    "SELECT "
                            + " c.circular_id , c.circular_serial_no ,c.circular_name  , c.created_by, " //3
                            + "  c.circular_status ,  c.creator_notes , c.validator_notes ,c.group_circular_id , c.new_circular_date  ,c.parent_circular_id,"//9
                            + " c.external_regulations ,  c.brief_about_it , c.issuing_authority , c.internal_policy , c.circular_no, g.group_circular_name, " //15
                            + " r.regulation_id , r.regulation_description, org.organisation_name as organisation_name," //19
                            + " group_concat(pm.product_name), group_concat(pm.product_id),t.theme_id,t.theme_name,c.organisation_id " //24
                            + " from circular c "
//                            + " left join organisation dept on dept.organisation_id = c.department_id and dept.organisation_type = 'Department' "
                            + " left join organisation org on org.organisation_id = c.organisation_id and org.organisation_type = 'Organisation' "
                            + " left join group_circular g on g.group_circular_id = c.group_circular_id "
                            + " left join theme t on t.theme_id = g.theme_id "
                            + " left join regulation r on r.circular_id = c.circular_id and r.is_active = true "
                            + " left join process_product_mapping ppm on ppm.circular_id = c.circular_id "
                            + " left join product_master pm on pm.product_id = ppm.product_id "
                            + " where c.circular_id = :circularID and c.is_active = true group by c.circular_id, r.regulation_id ",
            nativeQuery = true)
    List<Object[]> getCircularSummary(Integer circularID);


    @Query(value = "SELECT " +
            " r.risk_id, rm.circular_id , rm.regulation_id , r.level1_basel_business_line , r.level2_basel_business_line ,  " + //4
            " r.level1_event_category , r.level2_event_category , r.risk_description , r.risk_category , r.risk_owner ,  " + // 9
            " r.frequency , r.risk_number , r.risk_probability , r.risk_severity , rm.risk_mapping_id  " + //14
            " FROM risk_mapping rm " +
            " JOIN risk r ON rm.risk_id = r.risk_id"+
            " LEFT JOIN risk_control_mapping rcm on rcm.risk_mapping_id = rm.risk_mapping_id  " +
            " WHERE rm.circular_id = :circularID  AND (:regulationID IS NULL OR rm.regulation_id =:regulationID) and rm.is_active = true", nativeQuery = true)
    List<Object[]> getCircularRiskDetails(Integer circularID,Integer regulationID);

    @Query(value = "SELECT " +
            "cm.control_id , cm.control_description , cm.control_owner , cm.control_frequency , cm.level_of_review , cm.level_of_automation , " + //5
            " cm.level_of_detection , cm.coso_component , cm.control_number ,r.risk_description  " + //9
            " FROM risk_mapping rm " +
            " JOIN risk r ON rm.risk_id = r.risk_id"+
            " LEFT JOIN risk_control_mapping rcm on rcm.risk_mapping_id = rm.risk_mapping_id  " +
            " LEFT JOIN control_master cm on cm.control_id = rcm.control_id and cm.is_active = true  " +
            " WHERE rm.risk_mapping_id = :riskMappingID and rm.is_active = true and rcm.is_active=true", nativeQuery = true)
    List<Object[]> getCircularControlDetails(Integer riskMappingID);

    @Query(value = "select circular_status, count(*) from circular where is_active = 1 and  organisation_id = :organisationID group by circular_status", nativeQuery = true)
    List<Object[]> getCircularStatusWiseCount(Integer organisationID);
}
