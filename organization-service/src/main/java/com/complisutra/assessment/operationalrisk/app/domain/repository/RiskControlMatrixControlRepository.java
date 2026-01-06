package com.complisutra.assessment.operationalrisk.app.domain.repository;

import com.complisutra.assessment.operationalrisk.app.domain.entity.RiskControlMatrixControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface RiskControlMatrixControlRepository extends JpaRepository<RiskControlMatrixControl, Integer> {
//    @Query(value = "SELECT c.control_id, c.control_frequency FROM risk_control_mapping rcm"+
//            " JOIN control_master c ON rcm.control_id = c.control_id WHERE rcm.risk_id = :riskID", nativeQuery = true)
//    List<Object[]> findControlsByRiskId(@Param("riskId") Integer riskID);

    @Query(value = "SELECT " +
            "cm.control_id , cm.control_description , cm.control_owner , cm.control_frequency , cm.level_of_review , cm.level_of_automation , " + //5
            " cm.level_of_detection , cm.coso_component , cm.control_number ,r.risk_description  " + //9
            " FROM risk_mapping rm " +
            " JOIN risk r ON rm.risk_id = r.risk_id"+
            " LEFT JOIN risk_control_mapping rcm on rcm.risk_mapping_id = rm.risk_mapping_id  " +
            " LEFT JOIN control_master cm on cm.control_id = rcm.control_id and cm.is_active = true  " +
            " WHERE rm.risk_mapping_id = :riskMappingID and rm.is_active = true and rcm.is_active=true", nativeQuery = true)
    List<Object[]> findControlsByRiskId(Integer riskMappingID);


    @Query(value = "SELECT * FROM risk_control_matrix_control " +
            "WHERE (:riskControlMatrixRiskID IS NULL OR risk_control_matrix_risk_id = :riskControlMatrixRiskID) " ,
            nativeQuery = true)
    List<RiskControlMatrixControl> findByRiskControlMatrixRiskId(int riskControlMatrixRiskID);

    @Query(value = "SELECT rcmc.risk_control_matrix_control_id,rcmc.control_id,rcmc.level_of_automation,rcmc.level_of_review,rcmc.control_frequency,"+ //4
            " rcmc.level_of_detection,rcmc.performance_of_control,rcmc.risk_control_matrix_risk_id,c.control_description,c.control_owner,c.control_number"+ //10
            " FROM risk_control_matrix_control  rcmc " +
            " join control_master c on c.control_id = rcmc.control_id" +
            " WHERE rcmc.risk_control_matrix_risk_id = :riskControlMatrixRiskID " ,
            nativeQuery = true)
    List<Object []> findControlByRiskControlMatrixRiskId(int riskControlMatrixRiskID);

    @Modifying
    @Query("delete from RiskControlMatrixControl u where u.riskControlMatrixControlID = ?1")
    @Transactional
    void deleteRCSAControlByRiskControlMatrixControlID(int riskControlMatrixControlID);
}
