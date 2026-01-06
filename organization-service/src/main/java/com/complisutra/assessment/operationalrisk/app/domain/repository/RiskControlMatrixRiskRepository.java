package com.complisutra.assessment.operationalrisk.app.domain.repository;

import com.complisutra.assessment.operationalrisk.app.domain.entity.RiskControlMatrixRisk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Repository
public interface RiskControlMatrixRiskRepository extends JpaRepository<RiskControlMatrixRisk, Integer> {
    @Query(value = "SELECT rcmr.risk_control_matrix_risk_id,rcmr.risk_id,rcmr.risk_probability,rcmr.risk_severity,rcmr.frequency, " + //4
            " rcmr.risk_control_matrix_id,r.risk_owner,r.risk_number,r.risk_description,rcmr.process_id, rcmr.notes "+ //9
            " FROM risk_control_matrix_risk rcmr" +
            " join risk r on r.risk_id = rcmr.risk_id" +
            " WHERE rcmr.risk_control_matrix_id =:riskControlMatrixID " ,
            nativeQuery = true)
    List<Object[]> findRiskByRiskControlMatrixId(int riskControlMatrixID);

    @Modifying
    @Query("delete from RiskControlMatrixRisk u where u.riskControlMatrixRiskID = ?1")
    @Transactional
    void deleteRCSAControlByRiskControlMatrixControlID(int riskControlMatrixRiskID);


    @Query(value = "SELECT  r.risk_control_matrix_risk_id, r.risk_id, rm.process_id, r.risk_probability, " +
            " r.risk_severity, r.frequency, r.risk_control_matrix_id, r.residual_risk, r.residual_risk_interpretation, p.organisation_id "+
            " from risk_control_matrix_risk r join risk_mapping rm on rm.risk_id = r.risk_id and rm.is_active = 1 join process p on p.process_id = rm.process_id and p.status='APPROVED'"+
            "WHERE   (:riskControlMatrixID IS NULL OR risk_control_matrix_id = :riskControlMatrixID) " +
            " and (:processID = 0 or p.process_id = :processID) "+
            " and (:organisationID = 0 or p.organisation_id = :organisationID) "+
            " and (:departmentID = 0 or p.department_id = :departmentID) "
            ,nativeQuery = true)
    List<Object[]> findByRiskControlMatrixId(int riskControlMatrixID, int processID, int organisationID, int departmentID);
}
