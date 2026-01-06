package com.complisutra.assessment.scenario.app.domain.repository;

import com.complisutra.assessment.scenario.app.domain.entity.Scenario;
import com.complisutra.assessment.scenario.app.domain.entity.ScenarioHistoricData;
import com.complisutra.process.app.domain.entity.SubProcess;
import com.complisutra.product.app.domain.entity.ProductMaster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScenarioRepository extends JpaRepository<Scenario,Integer> {

    @Query(value = "SELECT * FROM scenario s " +
            "WHERE is_active = true " +
            " AND (:scenarioSerialNo IS NULL OR s.scenario_serial_no like :scenarioSerialNo%)"+
            " AND (:status IS NULL OR s.status in (:status)) "+
            "  AND (:organisationID IS NULL OR s.organisation_id = :organisationID) ORDER BY CAST(SUBSTRING(s.scenario_serial_no , 4) AS UNSIGNED) DESC",
            nativeQuery = true)
    Page<Scenario> findByIsActiveAndScenarioSerialNo(String[] status, String scenarioSerialNo, Integer organisationID, Pageable pageable);

}
