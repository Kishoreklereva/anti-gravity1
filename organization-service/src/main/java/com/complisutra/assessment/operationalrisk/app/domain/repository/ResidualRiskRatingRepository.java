package com.complisutra.assessment.operationalrisk.app.domain.repository;

import com.complisutra.assessment.operationalrisk.app.domain.entity.ResidualRiskRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResidualRiskRatingRepository extends JpaRepository<ResidualRiskRating, Integer> {

}
