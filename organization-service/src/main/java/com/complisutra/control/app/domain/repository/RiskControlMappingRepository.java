package com.complisutra.control.app.domain.repository;

import com.complisutra.circular.app.domain.entity.Circular;
import com.complisutra.control.app.domain.entity.RiskControlMapping;
import com.complisutra.risk.app.domain.entity.RiskMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RiskControlMappingRepository extends JpaRepository<RiskControlMapping,Integer> {

    @Query(value = "FROM RiskControlMapping WHERE isActive = true  AND riskMappingID = :riskMappingID  AND controlID=:controlID")
    RiskControlMapping findRiskControlByRiskMappingIDAndControlID(Integer riskMappingID, Integer controlID);

    List<RiskControlMapping> findByRiskMappingIDAndIsActive(Integer riskMappingID,boolean isActive);

    @Query(value = "FROM RiskControlMapping WHERE isActive = true  AND riskMappingID = :riskMappingID  AND controlID=:controlID")
    List<RiskControlMapping> findRiskControlMappingByRiskMappingIDAndControlID(Integer riskMappingID, Integer controlID);


}
