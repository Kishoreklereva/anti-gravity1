package com.complisutra.assessment.scenario.app.domain.repository;

import com.complisutra.assessment.scenario.app.domain.entity.ScenarioHistoricData;
import com.complisutra.process.app.domain.entity.SubProcess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScenarioDataRepository extends JpaRepository<ScenarioHistoricData,Integer> {
    List<ScenarioHistoricData> findByScenarioID(int scenarioID);

    List<ScenarioHistoricData> findByScenarioIDAndIsActive(int scenarioID, boolean isActive);

}
