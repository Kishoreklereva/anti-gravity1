package com.complisutra.circularentity.app.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.complisutra.circularentity.app.domain.entity.Obligation;

public interface ObligationRepository extends JpaRepository<Obligation, Integer> {
	
	 @Query(value = "SELECT * FROM obligations  " +
	            "WHERE risk_description=:risk",
	            nativeQuery = true)
Optional<Obligation>findByrisk(String risk);
}
