package com.complisutra.risk.app.domain.repository;

import com.complisutra.risk.app.domain.entity.RiskMapping;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface RiskMappingRepository extends JpaRepository<RiskMapping,Integer> {
    @Query(value = " SELECT r.risk_id, p.process_id,p.process_name, sp.sub_process_id,sp.sub_process_name,r.level1_basel_business_line,"+ //5
            " r.level2_basel_business_line, r.level1_event_category,r.level2_event_category,r.risk_description, " + //9
            " r.risk_category, r.risk_owner, r.frequency,r.risk_number,r.created_time,r.created_by,r.last_modified_by,r.last_modified_date,rm.risk_mapping_id "+
            " FROM risk_mapping rm " +
            " JOIN risk r ON rm.risk_id = r.risk_id " +
            " JOIN process p ON rm.process_id = p.process_id and p.is_active=true " +
            " LEFT JOIN sub_process sp ON rm.sub_process_id = sp.sub_process_id " +
            " WHERE rm.is_active = true " +
            " AND  rm.process_id = :processID  " +
            " AND (:riskDescription IS NULL OR r.risk_description like :riskDescription%) "+
            " AND (:riskNumber IS NULL OR r.risk_number like :riskNumber%)"
            ,nativeQuery = true)
    List<Object[]> findRiskMappingByRiskIDAndProcessID(Integer processID,String riskDescription, String riskNumber);


    @Query(value = "SELECT r.risk_id,c.circular_id,c.circular_name,rg.regulation_id,rg.regulation_description,r.level1_basel_business_line,"+ //5
            "r.level2_basel_business_line, r.level1_event_category,r.level2_event_category,r.risk_description, " + //9
            "r.risk_category, r.risk_owner, r.frequency,r.risk_number,r.created_time,r.created_by,r.last_modified_by,r.last_modified_date,rm.risk_mapping_id "+ //18
            "FROM risk_mapping rm " +
            " JOIN risk r ON rm.risk_id = r.risk_id " +
            "JOIN circular c ON rm.circular_id = c.circular_id AND c.is_active=true " +
            " LEFT JOIN regulation rg ON rm.regulation_id = rg.regulation_id " +
            "WHERE rm.is_active = true"+
            " AND rm.circular_id = :circularID "+
            "AND (:riskDescription IS NULL OR r.risk_description like :riskDescription%) "+
            "AND (:riskNumber IS NULL OR r.risk_number like :riskNumber%)",nativeQuery = true)
    List<Object[]> findRiskMappingByRiskIDAndCircularID(Integer circularID, String riskDescription, String riskNumber);


    @Query(value = "FROM RiskMapping WHERE isActive = true  AND riskID = :riskID  AND processID=:processID AND (:subProcessID IS NULL OR subProcessID =:subProcessID)")
    RiskMapping findRiskByRiskIDAndProcessID(Integer riskID, Integer processID,Integer subProcessID);

    @Query(value = "FROM RiskMapping WHERE riskID = :riskID  AND circularID=:circularID AND isActive = true AND (:regulationID IS NULL OR regulationID =:regulationID) ")
    RiskMapping findRiskByRiskIDAndCircularID(Integer riskID, Integer circularID,Integer regulationID);

    @Query(value = "FROM RiskMapping WHERE processID =:processID  AND isActive = true AND   (:subProcessID IS NULL OR subProcessID = :subProcessID)")
    List<RiskMapping> getRiskMappingByProcessIDAndSubProcessID(Integer processID,Integer subProcessID);

    @Query(value = "from RiskMapping where circularID =:circularID  AND isActive = true AND   (:regulationID IS NULL OR regulationID = :regulationID) ")
    List<RiskMapping> getRiskMappingByCircularIDAndRegulationID(Integer circularID,Integer regulationID);


    @Query(value =" select r.risk_id, p.process_id, sp.sub_process_id,r.level1_basel_business_line,r.level2_basel_business_line, r.level1_event_category,r.level2_event_category,r.risk_description,"+//7
    " r.risk_category, r.risk_owner, r.frequency,r.risk_number, r.risk_probability,"+ //12
    " r.risk_severity,  p.process_name ,"+ //14
    " c.circular_id,c.circular_name,rg.regulation_id,rg.regulation_description, sp.sub_process_name,r.risk_sub_category"+ //20
    " FROM risk_mapping rm " +
    " JOIN risk r ON rm.risk_id = r.risk_id " +
    " LEFT JOIN process p ON rm.process_id = p.process_id and p.is_active=true " +
    " LEFT JOIN circular c ON rm.circular_id = c.circular_id and c.is_active=true " +
    " LEFT JOIN sub_process sp ON rm.sub_process_id = sp.sub_process_id " +
    " LEFT JOIN regulation rg ON rm.regulation_id = rg.regulation_id " +
    " WHERE rm.is_active = true " +
    " AND  r.risk_id = :riskID  "
    ,nativeQuery = true)
    List<Object[]> findRiskMappingByRiskID(Integer riskID);


    @Query(value = "FROM RiskMapping WHERE  (:processID IS NULL OR processID =:processID)  AND (:circularID IS NULL OR circularID =:circularID)  AND   (:subProcessID IS NULL OR subProcessID = :subProcessID) AND   (:regulationID IS NULL OR regulationID = :regulationID) AND riskID=:riskID AND isActive = true")
    List<RiskMapping> getRiskMappingByProcessIDAndCircularID(Integer processID,Integer circularID,Integer subProcessID ,Integer regulationID,Integer riskID );


    @Query(value = "select rg.regulation_id,rg.regulation_description,r.risk_description,"+ //2
            "r.risk_category, r.risk_owner, r.risk_number ,rm.risk_mapping_id, rm.circular_id"+ //6
            " FROM  risk_mapping rm JOIN risk r ON rm.risk_id = r.risk_id"+
            " JOIN regulation rg ON rm.regulation_id = rg.regulation_id " +
            " WHERE r.is_active = true and rm.is_active=true AND  r.risk_id = :riskID " ,nativeQuery = true)
    List<Object[]> findByRegulationRiskID(Integer riskID);

    @Query(value = "select sp.sub_process_id,sp.sub_process_name,r.risk_description, "+//2
            "r.risk_category, r.risk_owner, r.risk_number,rm.risk_mapping_id, rm.process_id "+ //6
            " FROM  risk_mapping rm JOIN risk r ON rm.risk_id = r.risk_id"+
            " JOIN sub_process sp ON rm.sub_process_id = sp.sub_process_id " +
            " WHERE r.is_active = true and rm.is_active=true AND  r.risk_id = :riskID " ,nativeQuery = true)
    List<Object[]> findSubProcessByRiskID(Integer riskID);

    @Query(value = "select sp.sub_process_id,sp.sub_process_name,rg.regulation_id,rg.regulation_description,r.risk_description, "+//4
            "r.risk_category, r.risk_owner, r.risk_number,rm.risk_mapping_id, rm.process_id, rm.circular_id "+ //10
            " FROM risk_mapping rm "+
            " LEFT JOIN sub_process sp ON rm.sub_process_id = sp.sub_process_id"+
           " LEFT JOIN regulation rg ON rm.regulation_id = rg.regulation_id"+
           " LEFT JOIN risk r ON rm.risk_id = r.risk_id"+
           " WHERE rm.risk_id = :riskID and  r.is_active = true and rm.is_active=true "+
            "AND (rm.sub_process_id != 0 OR rm.regulation_id != 0)" ,nativeQuery = true)
    List<Object[]> findSubProcessAndRegulationByRiskID(Integer riskID);
    
    
    @Query(value = "SELECT * FROM risk_mapping "
    		+ "WHERE risk_id=:riskId AND regulation_id=:regulationId",
    		nativeQuery = true)
    Optional<RiskMapping> findRiskByRiskIDAndregulationID(Integer riskId, Integer regulationId);
}
