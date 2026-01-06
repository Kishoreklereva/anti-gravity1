package com.complisutra.risk.app.domain.repository;

import com.complisutra.control.app.domain.entity.Control;
import com.complisutra.risk.app.domain.entity.Risk;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RiskRepository extends JpaRepository<Risk,Integer> {

    Optional<Risk> findByRiskDescriptionAndIsActive(String controlDescription, boolean isActive);

    @Query(value = "select r.risk_id, p.process_id, sp.sub_process_id,r.level1_basel_business_line,r.level2_basel_business_line, r.level1_event_category,r.level2_event_category,r.risk_description," +//7
            " r.risk_category, r.risk_owner, r.frequency,r.risk_number,r.created_time,r.created_by,r.last_modified_by,r.last_modified_date,p.process_name ," +//16
            " c.circular_id,c.circular_name,rg.regulation_id,rg.regulation_name, sp.sub_process_name "+ //21
            " FROM  risk_mapping rm JOIN risk r ON rm.risk_id = r.risk_id"+
            " LEFT JOIN  process p ON rm.process_id = p.process_id" +
            " LEFT JOIN sub_process sp on rm.sub_process_id = sp.sub_process_id "+
            " LEFT JOIN  circular c ON rm.circular_id = c.circular_id " +
            " LEFT JOIN regulation rg ON rm.regulation_id = rg.regulation_id " +
            " WHERE p.is_active = true " +
            " AND (:riskDescription IS NULL OR r.risk_description like :riskDescription%)"+
            " AND (:processID IS NULL OR p.process_id =:processID)"+
            " AND (:riskNumber IS NULL OR r.risk_number like :riskNumber%)",
            nativeQuery = true)
    List<Object[]> findByRiskDescriptionAndNumber(String riskDescription, String riskNumber,Integer processID, Pageable pageable);


//    @Query(value = "SELECT * FROM risk WHERE risk_category = :riskCategory  AND is_active = true " , nativeQuery = true)
//    List<Risk> getRisksByCategory(String riskCategory);

    @Query(value = "SELECT * FROM risk " +
            "WHERE is_active = true " +
            " AND (:riskDescription IS NULL OR risk_description like :riskDescription%)"+
            " AND (:riskNumber IS NULL OR risk_number like :riskNumber%)"+
            " AND (:riskCategory IS NULL OR risk_category = :riskCategory)"+
            " AND (:riskSubCategory IS NULL OR risk_sub_category = :riskSubCategory)  ORDER BY CAST(SUBSTRING(risk_number, 3) AS UNSIGNED) DESC"
            ,nativeQuery = true)
    Page<Risk> findByIsActiveAndRiskDescriptionAndNumber(String riskDescription, String riskNumber, String riskCategory, String riskSubCategory,Pageable pageable);


    @Query(value = "select r.risk_id, p.process_id, sp.sub_process_id,r.level1_basel_business_line,r.level2_basel_business_line, r.level1_event_category,r.level2_event_category,r.risk_description," +//7
            " r.risk_category, r.risk_owner, r.frequency,r.risk_number,r.created_time,r.risk_probability, " +//13
            " r.risk_severity, " + //14
            " p.process_name , c.circular_id,c.circular_name,rg.regulation_id,rg.regulation_description, sp.sub_process_name , rm.risk_mapping_id"+ //21
            " FROM  risk_mapping rm JOIN risk r ON rm.risk_id = r.risk_id"+
            " LEFT JOIN  process p ON rm.process_id = p.process_id and  p.is_active=true" +
            " LEFT JOIN sub_process sp on rm.sub_process_id = sp.sub_process_id "+
            " LEFT JOIN  circular c ON rm.circular_id = c.circular_id  and c.is_active=true " +
            " LEFT JOIN regulation rg ON rm.regulation_id = rg.regulation_id " +
            " WHERE r.is_active = true and rm.is_active=true" +
            " AND (:riskDescription IS NULL OR r.risk_description like :riskDescription%)"+
            " AND (:riskNumber IS NULL OR risk_number like :riskNumber%)"+
            " AND (:processID IS NULL OR p.process_id =:processID)"+
            " AND (:circularID IS NULL OR c.circular_id = :circularID)"+
            " AND (:subProcessID IS NULL OR sp.sub_process_id = :subProcessID)"+
            " AND (:regulationID IS NULL OR rg.regulation_id = :regulationID)"+
            " AND (:riskCategory IS NULL OR r.risk_category = :riskCategory) ORDER BY CAST(SUBSTRING(r.risk_number, 3) AS UNSIGNED) DESC",nativeQuery = true)
    List<Object[]> getAllRiskByDescriptionAndNumber(String riskDescription,String riskNumber,String riskCategory, Integer processID,Integer circularID,Integer subProcessID ,Integer regulationID,Pageable pageable);

    @Query(value = "select r.risk_id, p.process_id,r.risk_description,r.risk_category, " +//3
            " r.risk_owner, r.frequency,r.risk_number,p.process_name ,rm.risk_mapping_id"+ //8
            " FROM  risk_mapping rm JOIN risk r ON rm.risk_id = r.risk_id"+
            " JOIN  process p ON rm.process_id = p.process_id and  p.is_active=true" +
            " LEFT JOIN sub_process sp on rm.sub_process_id = sp.sub_process_id and sp.is_active=true"+
            " WHERE r.is_active = true and rm.is_active=true and p.status='APPROVED' and p.process_id NOT IN(:processID) and r.risk_id =:riskID" ,nativeQuery = true)
    List<Object[]> findByRiskIDAnProcessID(Integer riskID,Integer processID);

    @Query(value =" select r.risk_id, r.level1_basel_business_line,r.level2_basel_business_line, r.level1_event_category,r.level2_event_category,r.risk_description,"+//5
   " r.risk_category, r.risk_owner, r.frequency,r.risk_number,r.created_time, r.risk_probability,"+ //11
   " r.risk_severity , " +  //12
   " r.created_by,r.last_modified_by,r.last_modified_date,"+ //15
   " p.process_id, p.process_name , sp.sub_process_id, sp.sub_process_name ,rm.risk_mapping_id"+ //20
    " FROM risk_mapping rm" +
    " JOIN risk r ON rm.risk_id = r.risk_id " +
    " JOIN   process p ON rm.process_id = p.process_id and p.is_active=true"+
    " LEFT JOIN sub_process sp ON rm.sub_process_id = sp.sub_process_id"+
    " WHERE rm.is_active = true and rm.risk_id=:riskID  and p.organisation_id = :organisationID and p.status = 'APPROVED' "+
    " AND (:processID IS NULL OR rm.process_id =:processID)"+
    " AND (:subProcessID IS NULL OR rm.sub_process_id = :subProcessID)",nativeQuery = true)
    List<Object[]> findProcessByRiskID(Integer riskID,Integer processID,Integer subProcessID,Integer organisationID);

    @Query(value =" select r.risk_id, r.level1_basel_business_line,r.level2_basel_business_line, r.level1_event_category,r.level2_event_category,r.risk_description,"+//5
   " r.risk_category, r.risk_owner, r.frequency,r.risk_number,r.created_time, r.risk_probability,"+ //11
   " r.risk_severity , " +  //12
    "r.created_by,r.last_modified_by,r.last_modified_date ,"+ //15
   " c.circular_id,c.circular_name,rg.regulation_id,rg.regulation_description,rm.risk_mapping_id"+ //20
    " FROM risk_mapping rm" +
    " JOIN risk r ON rm.risk_id = r.risk_id  "+
    " JOIN circular c ON rm.circular_id = c.circular_id and c.is_active=true" +
    " LEFT JOIN regulation rg ON rm.regulation_id = rg.regulation_id "+
    " WHERE rm.is_active = true and rm.risk_id=:riskID  and c.organisation_id = :organisationID  and  c.circular_status = 'APPROVED' "+
    " AND (:circularID IS NULL OR rm.circular_id = :circularID)"+
    " AND (:regulationID IS NULL OR rm.regulation_id = :regulationID)",nativeQuery = true)
    List<Object[]> findCircularByRiskID(Integer riskID,Integer circularID,Integer regulationID, Integer organisationID);

    @Query(value = "select r.risk_id, c.circular_id,r.risk_category, r.risk_owner, " +//3
            " r.frequency,r.risk_number,c.circular_name ," +//6
            " rm.risk_mapping_id,r.risk_description"+ //8
            " FROM  risk_mapping rm JOIN risk r ON rm.risk_id = r.risk_id"+
            " JOIN  circular c ON rm.circular_id = c.circular_id and c.is_active=true" +
            " LEFT JOIN regulation rg on rm.regulation_id = rg.regulation_id and rg.is_active=true"+
            " WHERE r.is_active = true and rm.is_active=true and c.circular_status='APPROVED' and c.circular_id NOT IN(:circularID) and r.risk_id =:riskID" ,nativeQuery = true)
    List<Object[]> findByRiskIDAndCircularID(Integer riskID,Integer circularID);

}
