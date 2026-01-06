package com.complisutra.control.app.domain.repository;

import com.complisutra.control.app.domain.entity.Control;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ControlRepository extends JpaRepository<Control,Integer> {
    Optional<Control> findByControlDescriptionAndIsActive(String controlDescription, boolean isActive);


    @Query(value = "SELECT * FROM control_master " +
            "WHERE is_active = true " +
            "AND (:controlDescription IS NULL OR control_description like :controlDescription%) ORDER BY CAST(SUBSTRING(control_number, 3) AS UNSIGNED) DESC"  ,
            nativeQuery = true)
    List<Control> findByIsActiveAndControlDescription(String controlDescription, Pageable pageable);

    @Query(value = "SELECT cm.control_number,cm.control_description,cm.control_owner,r.risk_description "+
            " FROM risk_mapping rm" +
            " JOIN risk r ON rm.risk_id = r.risk_id" +
            " JOIN risk_control_mapping rcm ON  rm.risk_mapping_id = rcm.risk_mapping_id" +
            " JOIN control_master cm ON rcm.control_id = cm.control_id" +
            " WHERE rcm.is_active=true AND rm.is_active=true AND rm.process_id=:processID",nativeQuery = true)
    List<Object[]> getRiskControlDescription(Integer processID);


    @Query(value = "SELECT cm.control_id, cm.control_description,cm.control_owner,cm.control_frequency,cm.level_of_review," +//4
            "cm.level_of_automation,cm.control_number,cm.coso_component,cm.level_of_detection,r.risk_description,rm.risk_mapping_id " +//11
            " FROM risk_mapping rm" +
            " JOIN risk r ON rm.risk_id = r.risk_id" +
            " JOIN risk_control_mapping rcm ON  rm.risk_mapping_id = rcm.risk_mapping_id" +
            " JOIN control_master cm ON rcm.control_id = cm.control_id" +
            " WHERE rcm.is_active=true AND rm.is_active=true AND rm.process_id=:processID",nativeQuery = true)
    List<Object[]> getControlForProcess(Integer processID);


    @Query(value = "SELECT cm.control_number,cm.control_description,cm.control_owner,r.risk_description "+
            " FROM risk_mapping rm" +
            " JOIN risk r ON rm.risk_id = r.risk_id" +
            " JOIN risk_control_mapping rcm ON  rm.risk_mapping_id = rcm.risk_mapping_id" +
            " JOIN control_master cm ON rcm.control_id = cm.control_id" +
            " WHERE rcm.is_active=true AND rm.is_active=true AND rm.circular_id=:circularID",nativeQuery = true)
    List<Object[]> getCircularRiskControlDescription(Integer circularID);

    @Query(value = "SELECT cm.control_id, cm.control_description,cm.control_owner,cm.control_frequency,cm.level_of_review," +//4
            "cm.level_of_automation,cm.control_number,cm.coso_component,cm.level_of_detection,r.risk_description,rm.risk_mapping_id" +//10
            " FROM risk_mapping rm" +
            " JOIN risk r ON rm.risk_id = r.risk_id" +
            " JOIN risk_control_mapping rcm ON  rm.risk_mapping_id = rcm.risk_mapping_id" +
            " JOIN control_master cm ON rcm.control_id = cm.control_id" +
            " WHERE rcm.is_active=true AND rm.is_active=true AND rm.circular_id=:circularID",nativeQuery = true)
    List<Object[]> getControlForCircular(Integer circularID);


    @Query(value = "SELECT cm.control_id, cm.control_description,cm.control_owner,r.risk_description, MIN(rm.risk_mapping_id),r.risk_id,cm.control_number" +//6
            " FROM risk_mapping rm" +
            " JOIN risk r ON rm.risk_id = r.risk_id" +
            " JOIN risk_control_mapping rcm ON  rm.risk_mapping_id = rcm.risk_mapping_id" +
            " JOIN control_master cm ON rcm.control_id = cm.control_id" +
            " WHERE rcm.is_active=true AND rm.is_active=true AND rm.risk_id=:riskID  GROUP BY cm.control_id",nativeQuery = true)
    List<Object[]> getControlForRiskId(Integer riskID);

}
