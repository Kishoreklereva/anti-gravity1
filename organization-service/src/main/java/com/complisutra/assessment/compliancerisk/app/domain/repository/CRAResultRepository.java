package com.complisutra.assessment.compliancerisk.app.domain.repository;

import com.complisutra.assessment.compliancerisk.app.domain.entity.CRAResult;
import com.complisutra.assessment.operationalrisk.app.domain.entity.RCSAResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CRAResultRepository extends JpaRepository<CRAResult, Integer> {

    List<CRAResult> findByComplianceRiskControlMatrixIDAndIsActive(int complianceRiskControlMatrixID, boolean isActive);

    @Modifying
    @Query("update CRAResult r set r.isActive = false where r.complianceRiskControlMatrixID = ?1")
    @Transactional
    void softDeleteById(int complianceRiskControlMatrixID);

    @Query(value = "select o.organisation_name, B.residual_risk, B.residual_risk_interpretation, A.organisation_residual_risk " +
            " from compliance_risk_control_matrix A join cra_result B on A.compliance_risk_control_matrix_id = B.compliance_risk_control_matrix_id join organisation o on o.organisation_id = B.reference_id " +
            " where A.is_active = 1 and B.is_active = 1  and B.type = :type and A.organisation_id = :organisationID " +
            "and assessment_start_year >= :startDate and assessment_end_year <= :endDate " , nativeQuery = true)
    List<Object[]> getCRDepartmentWiseResiduals(Integer organisationID, String startDate, String endDate, String type);

    @Query(value = "select organisation_residual_risk" +
            " from compliance_risk_control_matrix A" +
            " where A.is_active = 1  and A.organisation_id = :organisationID " +
            "and assessment_start_year >= :startDate and assessment_end_year <= :endDate order by compliance_risk_control_matrix_id desc " , nativeQuery = true)
    List<BigDecimal> getCROrganisationResiduals(Integer organisationID, String startDate, String endDate);

}
