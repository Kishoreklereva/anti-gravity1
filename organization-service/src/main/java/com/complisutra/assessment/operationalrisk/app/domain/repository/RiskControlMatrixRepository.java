package com.complisutra.assessment.operationalrisk.app.domain.repository;

import com.complisutra.assessment.operationalrisk.app.domain.entity.RiskControlMatrix;
import io.lettuce.core.dynamic.annotation.Param;
import org.hibernate.id.IntegralDataTypeHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RiskControlMatrixRepository extends JpaRepository<RiskControlMatrix, Integer> {

    @Query(value = "SELECT organisation_id " +
            " FROM organisation o" +
            " WHERE o.parent_id = :organisationID AND o.organisation_type = 'Department' and o.is_active=true",nativeQuery = true)
    List<Integer> findDeptIdsByOrgId(Integer organisationID);

    @Query(value = "SELECT  DISTINCT pm.product_id,pm.product_name"+
            " FROM product_master pm "+
            " JOIN organisation o ON pm.department_id =o.organisation_id"+
            " WHERE pm.department_id = :departmentID and pm.is_active=true",nativeQuery = true)
    List<Object [] > findProductIdsByDepartmentId(Integer departmentID);

    @Query(value = "SELECT DISTINCT p.process_id , p.process_serial_no , p.parent_process_id , p.process_name  , p.organisation_id " +
            " FROM process p "+
            " JOIN     process_product_mapping ppm ON p.process_id = ppm.process_id " +
            " JOIN     product_master pr ON ppm.product_id = pr.product_id" +
            " WHERE   pr.is_active=true and p.is_active=true and pr.product_id = :productID", nativeQuery = true)
    List<Object[]> getProcessesByProduct(Integer productID);

    @Query(value = "SELECT p.* FROM process p JOIN process_product_mapping ppm ON p.process_id = ppm.process_id WHERE ppm.product_id = :productID", nativeQuery = true)
    List<Object[]> findProcessesByProductId(@Param("productID") Integer productID);

    List<RiskControlMatrix> findByStatusAndIsActive(String status, boolean isActive);


//    @Query(value = "SELECT DISTINCT" +
//            " r.risk_id, r.level1_basel_business_line , r.level2_basel_business_line ,  " +  //2
//            " r.level1_event_category , r.level2_event_category , r.risk_description  , r.risk_owner ,  " +  //6
//            " r.frequency_of_the_activity , r.risk_number ,  r.risk_probability , r.risk_severity ,rm.risk_mapping_id   " +  //11
//            " FROM risk_mapping rm " +
//            " JOIN risk r ON rm.risk_id = r.risk_id"+
//            " JOIN process p ON rm.process_id = p.process_id"+
//           " left join sub_process sp on sp.process_id = p.process_id and sp.is_active = true"+
//            " JOIN process_product_mapping ppm ON p.process_id = ppm.process_id"+
//            " LEFT JOIN risk_control_mapping rcm ON rcm.risk_mapping_id = rm.risk_mapping_id  " +
//            " LEFT JOIN control_master c ON rcm.control_id = c.control_id " +
//            " WHERE rm.process_id = :processID  AND (:subProcessID IS NULL OR rm.sub_process_id = :subProcessID) AND rm.is_active = true", nativeQuery = true)
//    List<Object[]> getRiskDetails(@Param("processID") Integer processID, @Param("subProcessID") Integer subProcessID);

    @Query(value = "SELECT DISTINCT" +
            " r.risk_id, r.level1_basel_business_line , r.level2_basel_business_line ,  " +  //2
            " r.level1_event_category , r.level2_event_category , r.risk_description  , r.risk_owner ,  " +  //6
            " r.frequency , r.risk_number ,  r.risk_probability , r.risk_severity ,  " + //10
            "cm.control_id , cm.control_description , cm.control_owner , cm.control_frequency , cm.level_of_review , cm.level_of_automation , " + //16
            " cm.level_of_detection , cm.coso_component , cm.control_number ,r.risk_description  " +
            " FROM risk_mapping rm " +
            " JOIN risk r ON rm.risk_id = r.risk_id"+
            " JOIN process p ON rm.process_id = p.process_id"+
            " left join sub_process sp on sp.process_id = p.process_id and sp.is_active = true"+
            " LEFT JOIN risk_control_mapping rcm on rcm.risk_mapping_id = rm.risk_mapping_id  " +
            " LEFT JOIN control_master cm on cm.control_id = rcm.control_id and cm.is_active = true  " +
            " WHERE rm.process_id = :processID  AND (:subProcessID IS NULL OR rm.sub_process_id = :subProcessID) AND rm.is_active = true", nativeQuery = true)
    List<Object[]> getRiskDetails(@Param("processID") Integer processID, @Param("subProcessID") Integer subProcessID);

    @Query(value = "SELECT DISTINCT " +
            "cm.control_id , cm.control_description , cm.control_owner , cm.control_frequency , cm.level_of_review , cm.level_of_automation , " + //5
            " cm.level_of_detection , cm.coso_component , cm.control_number ,r.risk_description  " + //9
            " FROM risk_mapping rm " +
            " JOIN risk r ON rm.risk_id = r.risk_id"+
            "  JOIN risk_control_mapping rcm on rcm.risk_mapping_id = rm.risk_mapping_id  " +
            " LEFT JOIN control_master cm on cm.control_id = rcm.control_id and cm.is_active = true  " +
            " WHERE rm.risk_mapping_id = :riskMappingID and rm.is_active = true and rcm.is_active=true", nativeQuery = true)
    List<Object[]> getControlDetails(Integer riskMappingID);


    @Query(
            value =
                    "SELECT "+
                            " r.risk_id, r.level1_basel_business_line , r.level2_basel_business_line ,  "+ // 2
                            " r.level1_event_category , r.level2_event_category , r.risk_description  , r.risk_owner ,  "+ // 6
                            " r.frequency , r.risk_number ,  r.risk_probability , r.risk_severity ,  "+ // 10
                            " cm.control_id , cm.control_description , cm.control_owner , cm.control_frequency , cm.level_of_review , cm.level_of_automation , "+ // 16
                            " cm.level_of_detection , cm.coso_component , cm.control_number ,r.risk_description, p.process_id  "+
                            " from process p "+
                            " left join process_product_mapping ppm "+
                            " on ppm.process_id = p.process_id "+
                            " left join risk_mapping rm "+
                            " on rm.process_id = p.process_id and rm.is_active = 1"+
                            " left join risk r on r.risk_id = rm.risk_id"+
                            " left join risk_control_mapping rcm "+
                            " on rcm.risk_mapping_id = rm.risk_mapping_id and rcm.is_active = 1"+
                            " left join control_master cm "+
                            " on cm.control_id = rcm.control_id"+
                            " where p.department_id in (:departments)"+
                            " and p.status = 'APPROVED' "+
                            " and (:productID is null or ppm.product_id = :productID) "+
                            " and (:processID is null or p.process_id = :processID) ",
            nativeQuery = true)
    List<Object[]> fetchAllRisks(Integer[] departments, Integer productID, Integer processID);

    @Query(value = "select rc.risk_control_matrix_id,rc.organisation_id,rc.product_id,rc.process_id, "+ //4
            " rc.attachment_path,rc.timeline, rc.department_id,rc.status,rc.assessment_initiation," + //9
            " rc.assessment_performed_on,rc.notes , rc.rcsa_serial_no, "+ //12
            " org.organisation_name AS organisation_name,dept.organisation_name AS department_name,"+//14
            " pm.product_name,p.process_name, rc.rejection_notes ,rc.approver_notes, "+  //17
            " rc.created_time,rc.created_by,rc.last_modified_date,rc.last_modified_by "+  //17
            " FROM risk_control_matrix rc "+
            " left join organisation dept on dept.organisation_id = rc.department_id and dept.organisation_type = 'Department'"+
            " left join organisation org on org.organisation_id = rc.organisation_id and org.organisation_type = 'Organisation'"+
            " left join process p on rc.process_id = p.process_id and p.is_active = true " +
            " left join product_master pm on pm.product_id = rc.product_id " +
            " WHERE rc.is_active = true "+
            " AND (:rcsaSerialNo IS NULL OR rc.rcsa_serial_no like :rcsaSerialNo%)"+
            " AND (:status IS NULL OR rc.status in (:status)) "+
           "  AND (:organisationID IS NULL OR rc.organisation_id = :organisationID)"+
           "  AND (:startDate IS NULL OR rc.assessment_start_year >= :startDate)"+
           "  AND (:endDate IS NULL OR rc.assessment_end_year <= :endDate)"+
            " AND (:departmentID IS NULL OR rc.department_id = :departmentID)  ORDER BY CAST(SUBSTRING(rc.rcsa_serial_no , 6) AS UNSIGNED) DESC  ",nativeQuery = true)
    Page<Object[]> findAllRcsa(String[] status, String rcsaSerialNo,Integer organisationID ,Integer departmentID, String startDate, String endDate, Pageable pageable);


    @Query(value = "select rc.risk_control_matrix_id,rc.organisation_id,rc.department_id,pm.product_name,rc.product_id,"+ //4
            "rc.process_id,p.process_name, org.organisation_name AS organisation_name,dept.organisation_name AS department_name,"+ //8
            "rc.status,rc.attachment_path, rc.assessment_start_year, rc.assessment_end_year,rc.notes,rc.rcsa_serial_no,rc.timeline, rc.rejection_notes, rc.approver_notes "+ //17
            " FROM risk_control_matrix rc"+
            " left join organisation dept on dept.organisation_id = rc.department_id and dept.organisation_type = 'Department'"+
            " left join organisation org on org.organisation_id = rc.organisation_id and org.organisation_type = 'Organisation'"+
            " left join product_master pm on pm.product_id = rc.product_id"+
            " left join process p on rc.process_id = p.process_id and p.is_active = true "+
            " left join process_product_mapping ppm on ppm.process_id = p.process_id"+
//    " left join sub_process sp on rc.sub_process_id = sp.sub_process_id and sp.is_active = true"+
            " WHERE rc.is_active = true AND rc.risk_control_matrix_id = :riskControlMatrixID", nativeQuery = true)
    List<Object[]> getRcsaDetails(Integer riskControlMatrixID);

    @Query(value = "select process_id, product_id from process_product_mapping where process_id in (:processIDs)", nativeQuery = true)
    List<Object[]> getProductFromProcess(Integer[] processIDs);

    @Query(value = "select process_id, department_id from process where process_id in (:processIDs)", nativeQuery = true)
    List<Object[]> getDepartmentsFromProcess(Integer[] processIDs);

    @Query(value = "select p.process_id, p.department_id, ppm.product_id from process p join  process_product_mapping ppm on ppm.process_id = p.process_id where p.process_id in (:processIDs)", nativeQuery = true)
    List<Object[]> getDepartmentProductMappingByProcess(Integer[] processIDs);

    @Query(value = "select p.process_name from process p  where p.process_id = :processID", nativeQuery = true)
    List<String> getProcessName(Integer processID);

    @Query(value = "select p.product_name from product_master p  where p.product_id = :productID", nativeQuery = true)
    List<String> getProductName(Integer productID);

    @Query(value = "select o.organisation_name from organisation o  where o.organisation_id = :organisationID and o.organisation_type = :organisationType", nativeQuery = true)
    List<String> getOrganisationName(Integer organisationID, String organisationType);

  @Query(
      value =
          "select max(rm.risk_mapping_id), max(r.risk_number), max(r.risk_description) , max(r.risk_id), max(rcm.residual_risk), max(rcm.residual_risk_interpretation)" +
                  " from risk_control_matrix_risk rcm join risk_mapping rm on rm.risk_id = rcm.risk_id and rm.is_active = 1 "+
                  " join risk r on r.risk_id = rm.risk_id " +
                  " where (:processID is null or rm.process_id = :processID )" +
                  " and  (:riskControlMatrixId is null or rcm.risk_control_matrix_id = :riskControlMatrixId)" +
                  "and rm.is_active = 1 " +
                  " group by rm.risk_mapping_id ",
      nativeQuery = true)
  List<Object[]> getRiskDetail(Integer processID, Integer riskControlMatrixId);
}

