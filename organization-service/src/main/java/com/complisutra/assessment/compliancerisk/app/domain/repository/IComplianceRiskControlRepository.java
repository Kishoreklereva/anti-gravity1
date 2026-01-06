package com.complisutra.assessment.compliancerisk.app.domain.repository;

import com.complisutra.assessment.compliancerisk.app.domain.entity.ComplianceRiskControlMatrix;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IComplianceRiskControlRepository extends JpaRepository<ComplianceRiskControlMatrix,Integer> {
    @Query(value = "SELECT gc.group_circular_id,gc.group_circular_name,gc.group_circular_description,gc.theme_id,gc.scope,t.theme_name AS themeName,o.organisation_name AS organisationName " + //6
            "FROM group_circular gc " +
            " JOIN theme t ON gc.theme_id= t.theme_id " +
            " JOIN organisation o ON gc.organisation_id = o.organisation_id " +
            " WHERE gc.is_active = true and t.is_active=true" +
            " AND gc.theme_id=:themeID AND gc.department_id =:organisationID",
            nativeQuery = true)
    List<Object[]> findByThemeIDAndOrganisationID(Integer themeID, Integer organisationID);

    @Query(
            value =
                    "SELECT "+
                            " r.risk_id, r.level1_basel_business_line , r.level2_basel_business_line ,  "+ // 2
                            " r.level1_event_category , r.level2_event_category , r.risk_description  , r.risk_owner ,  "+ // 6
                            " r.frequency , r.risk_number ,   "+ // 8
                            " cm.control_id , cm.control_description , cm.control_owner , cm.control_frequency , cm.level_of_review , cm.level_of_automation , "+ // 14
                            " cm.level_of_detection , cm.coso_component , cm.control_number ,c.circular_id,t.theme_id,gc.group_circular_id  "+//20
                            " from risk_mapping rm "+
                            " join risk r on r.risk_id = rm.risk_id and rm.is_active = 1 "+
                            " join circular c on rm.circular_id = c.circular_id "+
                            " join group_circular gc on gc.group_circular_id = c.group_circular_id "+
                            " join theme t on t.theme_id = gc.theme_id "+
                            " JOIN organisation o ON gc.department_id = o.organisation_id"+
                            " left join risk_control_mapping rcm "+
                            " on rcm.risk_mapping_id = rm.risk_mapping_id and rcm.is_active = 1"+
                            " left join control_master cm "+
                            " on cm.control_id = rcm.control_id"+
                            " where gc.department_id in (:departments) "+
                            " and c.circular_status = 'APPROVED' "+
                            " and (:themeID is null or t.theme_id = :themeID) "+
                            " and (:groupCircularID is null or gc.group_circular_id = :groupCircularID) "+
                            " and (:circularID is null or c.circular_id = :circularID) ",
            nativeQuery = true)
    List<Object[]> fetchAllRisks(Integer[] departments, Integer themeID, Integer groupCircularID, Integer circularID);

    @Query(value = "select circular_id, group_circular_id from circular where circular_id in (:circularID)", nativeQuery = true)
    List<Object[]> getGcFromCircular(Integer[] circularID);

    @Query(value = "select c.circular_id, gc.department_id from circular c join group_circular gc on c.group_circular_id = gc.group_circular_id where c.circular_id in (:circularID)", nativeQuery = true)
    List<Object[]> getDepartmentsFromCircular(Integer[] circularID);


    @Query(value = "select c.circular_id, gc.theme_id from circular c join group_circular gc on c.group_circular_id = gc.group_circular_id"+
            " where circular_id in (:circularID)", nativeQuery = true)
    List<Object[]> getThemeFromCircular(Integer[] circularID);

    @Query(value = "select c.circular_name from circular c  where c.circular_id = :circularID", nativeQuery = true)
    List<String> getCircularName(Integer circularID);

    @Query(value = "select t.theme_name from theme t  where t.theme_id = :themeID", nativeQuery = true)
    List<String> getThemeName(Integer themeID);

    @Query(value = "select gc.group_circular_name from group_circular gc  where gc.group_circular_id = :groupCircularID", nativeQuery = true)
    List<String> getGroupCircularName(Integer groupCircularID);

    @Query(
            value =
                    "select max(rm.risk_mapping_id), max(r.risk_number), max(r.risk_description) , max(r.risk_id), max(rcm.residual_risk), max(rcm.residual_risk_interpretation)" +
                            " from compliance_risk_control_matrix_risk rcm join risk_mapping rm on rm.risk_id = rcm.risk_id and rm.is_active = 1 "+
                            " join risk r on r.risk_id = rm.risk_id " +
                            " where (:circularID is null or rm.circular_id = :circularID ) "+
                            " and  (:complianceRiskControlMatrixID is null or rcm.compliance_risk_control_matrix_id = :complianceRiskControlMatrixID)" +
                            " and  rm.is_active = 1 " +
                            " group by rm.risk_mapping_id ",
            nativeQuery = true)
    List<Object[]> getRiskDetails(Integer circularID,Integer complianceRiskControlMatrixID);

    @Query(value = "select rc.compliance_risk_control_matrix_id,rc.organisation_id,rc.department_id,rc.circular_id,rc.theme_id,t.theme_name,"+ //5
            " gc.group_circular_name,rc.group_circular_id,c.circular_name, org.organisation_name AS organisation_name,dept.organisation_name AS department_name,"+ //10
            " rc.notes,rc.status,rc.attachment_path, rc.assessment_start_year, rc.assessment_end_year,rc.cra_serial_no,rc.timeline, rc.rejection_notes, rc.approver_notes "+ //19
            " FROM compliance_risk_control_matrix rc "+
            " left join organisation dept on dept.organisation_id = rc.department_id and dept.organisation_type = 'Department' "+
            " left join organisation org on org.organisation_id = rc.organisation_id and org.organisation_type = 'Organisation'"+
            "  left join circular c on rc.circular_id = c.circular_id and c.is_active = true "+
            " left join group_circular gc on gc.group_circular_id = rc.group_circular_id"+
            " left join theme t on t.theme_id = rc.theme_id" +
            " WHERE rc.is_active = true AND rc.compliance_risk_control_matrix_id = :complianceRiskControlMatrixID", nativeQuery = true)
    List<Object[]> getCRADetails(Integer complianceRiskControlMatrixID);

    @Query(value = "select rc.compliance_risk_control_matrix_id,rc.organisation_id,rc.circular_id,rc.theme_id,rc.group_circular_id, "+ //4
            " rc.attachment_path,rc.timeline, rc.department_id,rc.status,rc.assessment_initiation," + //9
            " rc.assessment_performed_on,rc.notes , rc.cra_serial_no, "+ //12
            " org.organisation_name AS organisation_name,dept.organisation_name AS department_name,"+//14
            " c.circular_name, rc.rejection_notes ,rc.approver_notes, t.theme_name,gc.group_circular_name,"+  //19
            " rc.created_time,rc.created_by,rc.last_modified_by,rc.last_modified_date"+  //19
            " FROM compliance_risk_control_matrix rc "+
            " left join organisation dept on dept.organisation_id = rc.department_id and dept.organisation_type = 'Department'"+
            " left join organisation org on org.organisation_id = rc.organisation_id and org.organisation_type = 'Organisation'"+
            "  left join circular c on rc.circular_id = c.circular_id and c.is_active = true "+
            " left join group_circular gc on gc.group_circular_id = rc.group_circular_id"+
            " left join theme t on t.theme_id = rc.theme_id" +
            " WHERE rc.is_active = true "+
            " AND (:craSerialNo IS NULL OR rc.cra_serial_no like :craSerialNo%)"+
            " AND (:status IS NULL OR rc.status in (:status)) "+
            "  AND (:organisationID IS NULL OR rc.organisation_id = :organisationID)"+
            "  AND (:startDate IS NULL OR rc.assessment_start_year >= :startDate)"+
            "  AND (:endDate IS NULL OR rc.assessment_end_year <= :endDate)"+
            " AND (:departmentID IS NULL OR rc.department_id = :departmentID) ORDER BY CAST(SUBSTRING(rc.cra_serial_no , 5) AS UNSIGNED) DESC ",nativeQuery = true)
    Page<Object[]> findAllRcsa(String[] status, String craSerialNo, Integer organisationID , Integer departmentID, String startDate, String endDate, Pageable pageable);

    List<ComplianceRiskControlMatrix> findByStatusAndIsActive(String status,boolean isActive);

}
