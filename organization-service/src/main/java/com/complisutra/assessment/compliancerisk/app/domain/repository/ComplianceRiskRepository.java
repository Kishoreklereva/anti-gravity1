package com.complisutra.assessment.compliancerisk.app.domain.repository;

import com.complisutra.assessment.compliancerisk.app.domain.entity.ComplianceRiskControlMatrixRisk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ComplianceRiskRepository extends JpaRepository<ComplianceRiskControlMatrixRisk,Integer> {

    @Modifying
    @Query("delete from ComplianceRiskControlMatrixRisk u where u.complianceRiskControlMatrixRiskID = ?1")
    @Transactional
    void deleteCRAControlByRiskControlMatrixControlID(int complianceRiskControlMatrixRiskID);

    @Query(value = "SELECT  r.compliance_risk_control_matrix_risk_id, r.risk_id, rm.circular_id, r.on_business_continuity,r.penalties,r.legal_action," + //5
            " r.reputation,r.change_in_regulation,r.change_in_business,r.change_in_process,r.external_panel_action_by_regulation,r.level_of_training_and_awareness," + //11
            " r.frequency, r.compliance_risk_control_matrix_id, r.residual_risk, r.residual_risk_interpretation, c.organisation_id,gc.department_id "+ //17
            " from compliance_risk_control_matrix_risk r join risk_mapping rm on rm.risk_id = r.risk_id and rm.is_active = 1 join circular c on c.circular_id = rm.circular_id and c.circular_status='APPROVED' "+
            " join group_circular gc on gc.group_circular_id = c.group_circular_id "+
            " WHERE (:complianceRiskControlMatrixID IS NULL OR compliance_risk_control_matrix_id = :complianceRiskControlMatrixID) " +
            " and (:circularID = 0 or c.circular_id = :circularID) "+
            " and (gc.department_id in (:organisationID)) "
            ,nativeQuery = true)
    List<Object[]> findByComplianceRiskControlMatrixId(Integer complianceRiskControlMatrixID, Integer circularID, Integer[] organisationID);

    @Query(value = "SELECT rcmr.compliance_risk_control_matrix_risk_id,rcmr.risk_id,rcmr.on_business_continuity,rcmr.penalties,rcmr.legal_action," +//4
            "rcmr.reputation,rcmr.change_in_regulation,rcmr.change_in_business,rcmr.change_in_process,rcmr.external_panel_action_by_regulation,"+//9
             "rcmr.level_of_training_and_awareness,rcmr.frequency, " +  //11
            "rcmr.compliance_risk_control_matrix_id,r.risk_owner,r.risk_number,r.risk_description,rcmr.circular_id, rcmr.notes "+ //17
            " FROM compliance_risk_control_matrix_risk rcmr" +
            " join risk r on r.risk_id = rcmr.risk_id" +
            " WHERE rcmr.compliance_risk_control_matrix_id =:complianceRiskControlMatrixID " ,
            nativeQuery = true)
    List<Object[]> findRiskByRiskControlMatrixId(int complianceRiskControlMatrixID);

}
