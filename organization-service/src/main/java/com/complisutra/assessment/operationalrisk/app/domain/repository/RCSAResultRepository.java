package com.complisutra.assessment.operationalrisk.app.domain.repository;

import com.complisutra.assessment.operationalrisk.app.domain.entity.RCSAResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface RCSAResultRepository extends JpaRepository<RCSAResult, Integer> {

    //boolean isActive
    List<RCSAResult> findByRiskControlMatrixIdAndIsActive(int riskControlMatrixID, boolean isActive);

    @Modifying
    @Query("update RCSAResult r set r.isActive = false where r.riskControlMatrixId = ?1")
    @Transactional
    void softDeleteById(int riskControlMatrixId);

    @Query(value = "select o.organisation_name, B.residual_risk, B.residual_risk_interpretation, A.organisation_residual_risk " +
            " from risk_control_matrix A join rcsa_result B on A.risk_control_matrix_id = B.risk_control_matrix_id join organisation o on o.organisation_id = B.reference_id " +
            " where A.is_active = 1 and B.is_active = 1  and B.type = :type and A.organisation_id = :organisationID " +
            "and assessment_start_year >= :startDate and assessment_end_year <= :endDate " , nativeQuery = true)
    List<Object[]> getORDepartmentWiseResiduals(Integer organisationID, String startDate, String endDate, String type);

    @Query(value = "select organisation_residual_risk" +
            " from risk_control_matrix A" +
            " where A.is_active = 1  and A.organisation_id = :organisationID " +
            "and assessment_start_year >= :startDate and assessment_end_year <= :endDate order by risk_control_matrix_id desc " , nativeQuery = true)
    List<BigDecimal> getOROrganisationResiduals(Integer organisationID, String startDate, String endDate);



}
