package com.complisutra.assessment.selfcertification.app.domain.repository;

import com.complisutra.assessment.selfcertification.app.domain.entity.SelfCertificationMatrixRisk;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface SelfCertificationMatrixRiskRepository extends JpaRepository<SelfCertificationMatrixRisk,Integer> {

    @Modifying
    @Query("delete from SelfCertificationMatrixRisk u where u.selfCertificationMatrixID = ?1")
    @Transactional
    void deleteSelfCertificationRisk(int selfCertificationMatrixID);

    @Query(value = " select s.self_certification_matrix_risk_id, s.risk_id, s.circular_id, s.self_certification_matrix_id, s.breach_id, s.self_certification_rating, " +
            " r.risk_number, r.risk_description, r.risk_owner , MAX(rm.risk_mapping_id) AS risk_mapping_id "+
            " FROM self_certification_matrix_risk s" +
            " join risk r on r.risk_id = s.risk_id" +
            " join risk_mapping rm on rm.risk_id = r.risk_id and rm.is_active = 1 and s.circular_id = rm.circular_id "+
            " WHERE s.self_certification_matrix_id =:selfCertificationMatrixID GROUP BY s.risk_id, s.self_certification_matrix_risk_id" ,
            nativeQuery = true)
    List<Object[]> findRiskBySelfCertificationMatrixId(int selfCertificationMatrixID);


    @Query(value = "SELECT c.control_id, c.control_description,c.control_owner,c.control_number"+
            " FROM risk_mapping  rm " +
            " join risk_control_mapping rcm on rcm.risk_mapping_id = rm.risk_mapping_id and rm.is_active = 1 "+
            " join control_master c on c.control_id = rcm.control_id" +
            " WHERE rm.risk_mapping_id = :riskMappingID  and rm.circular_id = :circularID " ,
            nativeQuery = true)
    List<Object []> findControlByRiskID(int riskMappingID, int circularID);


}
