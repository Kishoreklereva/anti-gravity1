package com.complisutra.assessment.compliancerisk.app.domain.repository;

import com.complisutra.assessment.compliancerisk.app.domain.entity.ComplianceRiskControlMatrixControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ComplianceControlRepository extends JpaRepository<ComplianceRiskControlMatrixControl,Integer> {

    @Modifying
    @Query("delete from ComplianceRiskControlMatrixControl u where u.complianceRiskControlMatrixControlID = ?1")
    @Transactional
    void deleteCRAControlByRiskControlMatrixControlID(int complianceRiskControlMatrixControlID);

    @Query(value = "SELECT * FROM compliance_risk_control_matrix_control " +
            "WHERE (:complianceRiskControlMatrixRiskID IS NULL OR compliance_risk_control_matrix_risk_id = :complianceRiskControlMatrixRiskID) " ,
            nativeQuery = true)
    List<ComplianceRiskControlMatrixControl> findByComplianceRiskControlMatrixRiskId(int complianceRiskControlMatrixRiskID);


    @Query(value = "SELECT * FROM compliance_risk_control_matrix_control " +
            "WHERE (:complianceRiskControlMatrixRiskID IS NULL OR compliance_risk_control_matrix_risk_id = :complianceRiskControlMatrixRiskID) " ,
            nativeQuery = true)
    List<ComplianceRiskControlMatrixControl> findByRiskControlMatrixRiskId(int complianceRiskControlMatrixRiskID);

    @Query(value = "SELECT rcmc.compliance_risk_control_matrix_control_id,rcmc.control_id,rcmc.level_of_automation,rcmc.level_of_review,rcmc.control_frequency,"+ //4
            " rcmc.level_of_detection,rcmc.performance_of_control,rcmc.compliance_risk_control_matrix_risk_id,c.control_description,c.control_owner,c.control_number"+ //10
            " FROM compliance_risk_control_matrix_control  rcmc " +
            " join control_master c on c.control_id = rcmc.control_id" +
            " WHERE rcmc.compliance_risk_control_matrix_risk_id = :complianceRiskControlMatrixRiskID " ,
            nativeQuery = true)
    List<Object []> findControlByRiskControlMatrixRiskId(int complianceRiskControlMatrixRiskID);

}
